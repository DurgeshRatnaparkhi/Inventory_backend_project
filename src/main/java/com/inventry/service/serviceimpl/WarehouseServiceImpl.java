package com.inventry.service.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inventry.config.AuditorAwareImpl;
import com.inventry.dto.WarehouseHistoryDto;
import com.inventry.model.Warehouse;
import com.inventry.model.WarehouseHistory;
import com.inventry.repository.WarehouseHistoryRepository;
import com.inventry.repository.WarehouseRepository;
import com.inventry.service.WarehouseService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class WarehouseServiceImpl implements WarehouseService {

    private static final Logger logger = LogManager.getLogger(WarehouseServiceImpl.class);

    private final WarehouseRepository warehouseRepository;
    private final WarehouseHistoryRepository warehouseHistoryRepository;
    private final ObjectMapper objectMapper;

    // Constructor to initialize repositories and ObjectMapper
    public WarehouseServiceImpl(WarehouseRepository warehouseRepository,
                                WarehouseHistoryRepository warehouseHistoryRepository) {
        this.warehouseRepository = warehouseRepository;
        this.warehouseHistoryRepository = warehouseHistoryRepository;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule()); // Support for Java 8 date/time serialization
    }

    // Helper method to save warehouse history
    private void saveHistory(Warehouse oldWarehouse, Warehouse newWarehouse, String action, String changedBy) {
        try {
            WarehouseHistory history = WarehouseHistory.builder()
                    .warehouseId(newWarehouse != null ? newWarehouse.getId() : oldWarehouse.getId())
                    .action(action)
                    .oldData(oldWarehouse != null ? objectMapper.writeValueAsString(oldWarehouse) : null)
                    .newData(newWarehouse != null ? objectMapper.writeValueAsString(newWarehouse) : null)
                    .changedBy(changedBy)
                    .changedAt(LocalDateTime.now())
                    .build();
            warehouseHistoryRepository.save(history);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Fetch all warehouses with pagination, sorted ascending by name
    @Override
    public Page<Warehouse> getAll(Pageable pageable) {
        if (logger.isInfoEnabled()) {
            logger.info("Fetching all warehouses with pagination in ascending order by name");
        }
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "name"));
        return warehouseRepository.findAll(sortedPageable);
    }

    // Get warehouse by ID, throws exception if not found
    @Override
    public Warehouse getById(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Warehouse not found with id " + id));
    }

    // Create a new warehouse with generated code and save history
    @Override
    public Warehouse create(Warehouse warehouse) {
        warehouse.setCode(generateWarehouseCode());
        AuditorAwareImpl.setAuditor("admin@company.com"); // Set current auditor
        Warehouse saved = warehouseRepository.save(warehouse);
        AuditorAwareImpl.clear(); // Clear auditor
        saveHistory(null, saved, "CREATED", "admin");
        return saved;
    }

    // Update warehouse details and save history
    @Override
    public Warehouse update(Long id, Warehouse updatedWarehouse) {
        Warehouse existing = getById(id);
        Warehouse oldCopy = objectMapper.convertValue(existing, Warehouse.class); // Preserve old data

        existing.setName(updatedWarehouse.getName());
        existing.setLocation(updatedWarehouse.getLocation());
        existing.setCity(updatedWarehouse.getCity());
        existing.setState(updatedWarehouse.getState());

        AuditorAwareImpl.setAuditor("manager@company.com"); // Set current auditor
        Warehouse saved = warehouseRepository.save(existing);
        AuditorAwareImpl.clear();

        saveHistory(oldCopy, saved, "UPDATED", "manager@company.com");
        return saved;
    }

    // Delete warehouse and save history
    @Override
    public void delete(Long id) {
        Warehouse existing = getById(id);
        saveHistory(existing, null, "DELETED", "admin");
        warehouseRepository.delete(existing);
    }

    // Filter warehouses based on optional city, state, location with pagination
    @Override
    public Page<Warehouse> filter(Optional<String> city, Optional<String> state, Optional<String> location, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "name")); // Sort descending by name
        return warehouseRepository.filter(
                city.orElse(null),
                state.orElse(null),
                location.orElse(null),
                sortedPageable
        );
    }

    // Fetch all warehouse history records
    @Override
    public List<WarehouseHistory> getAllWarehouseHistory() {
        return warehouseHistoryRepository.findAll();
    }

    // Generate unique warehouse code based on current time
    private String generateWarehouseCode() {
        String prefix = "WH";
        String time = new SimpleDateFormat("HHmmss").format(new Date());
        return prefix + time;
    }

    // Fetch formatted warehouse history for display
    @Override
    public List<WarehouseHistoryDto> getFormattedHistory() {
        return warehouseHistoryRepository.findAll().stream().map(h -> {
            WarehouseHistoryDto dto = new WarehouseHistoryDto();
            dto.setId(h.getId());
            dto.setWarehouseId(h.getWarehouseId());
            dto.setAction(h.getAction());
            dto.setChangedBy(h.getChangedBy());
            dto.setChangedAt(h.getChangedAt());

            try {
                if (h.getOldData() != null) {
                    Map<?, ?> oldMap = objectMapper.readValue(h.getOldData(), Map.class);
                    dto.setOldData(Map.of(
                            "name", oldMap.get("name"),
                            "location", oldMap.get("location")
                    ));
                }
                if (h.getNewData() != null) {
                    Map<?, ?> newMap = objectMapper.readValue(h.getNewData(), Map.class);
                    if ("CREATED".equals(h.getAction())) {
                        dto.setNewData(Map.of(
                                "name", newMap.get("name"),
                                "code", newMap.get("code"),
                                "location", newMap.get("location"),
                                "city", newMap.get("city"),
                                "state", newMap.get("state")
                        ));
                    } else {
                        dto.setNewData(Map.of(
                                "name", newMap.get("name"),
                                "location", newMap.get("location")
                        ));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            return dto;
        }).toList();
    }

    // Fetch warehouses managed by a specific manager with pagination
    @Override
    public Page<Warehouse> getWarehousesByManager(Long managerId, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "name"));
        return warehouseRepository.findByManagerId(managerId, sortedPageable);
    }
}
