package com.inventry.service.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventry.model.Warehouse;
import com.inventry.model.WarehouseHistory;
import com.inventry.repository.WarehouseHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class WarehouseHistoryServiceImpl {

    @Autowired
    private WarehouseHistoryRepository repository;

    // ObjectMapper for converting warehouse objects to JSON strings
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Save history record when a warehouse is created
    public void saveCreateHistory(Warehouse w, String user) {
        try {
            // Convert warehouse details to JSON
            String newJson = objectMapper.writeValueAsString(Map.of(
                    "name", w.getName(),
                    "code", w.getCode(),
                    "location", w.getLocation(),
                    "city", w.getCity(),
                    "state", w.getState()
            ));

            // Create and populate WarehouseHistory entity
            WarehouseHistory h = new WarehouseHistory();
            h.setWarehouseId(w.getId());
            h.setAction("CREATED");
            h.setChangedBy(user);
            h.setChangedAt(LocalDateTime.now());
            h.setOldData(null); // No old data for creation
            h.setNewData(newJson);

            repository.save(h);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Save history record when a warehouse is updated
    public void saveUpdateHistory(Warehouse oldW, Warehouse newW, String user) {
        try {
            // Convert old and new warehouse details to JSON
            String oldJson = objectMapper.writeValueAsString(Map.of(
                    "name", oldW.getName(),
                    "location", oldW.getLocation()
            ));
            String newJson = objectMapper.writeValueAsString(Map.of(
                    "name", newW.getName(),
                    "location", newW.getLocation()
            ));

            // Create and populate WarehouseHistory entity
            WarehouseHistory h = new WarehouseHistory();
            h.setWarehouseId(newW.getId());
            h.setAction("UPDATED");
            h.setChangedBy(user);
            h.setChangedAt(LocalDateTime.now());
            h.setOldData(oldJson);
            h.setNewData(newJson);

            repository.save(h);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Retrieve paginated warehouse history records
    public Page<WarehouseHistory> getPaginatedHistory(int page, int size) {
        // Sort by changedAt in descending order to get latest changes first
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "changedAt"));
        return repository.findAll(pageable);
    }
}
