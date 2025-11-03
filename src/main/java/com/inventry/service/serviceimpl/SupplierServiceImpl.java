package com.inventry.service.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventry.dto.SupplierDTO;
import com.inventry.model.Supplier;
import com.inventry.model.SupplierHistory;
import com.inventry.model.User;
import com.inventry.repository.SupplierRepository;
import com.inventry.repository.SupplierHistoryRepository;
import com.inventry.repository.UserRepository;
import com.inventry.service.SupplierService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private static final Logger logger = LogManager.getLogger(SupplierServiceImpl.class);

    private final SupplierRepository supplierRepository;
    private final SupplierHistoryRepository supplierHistoryRepository;
    private final UserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Get currently logged-in user's full name from SecurityContext
    private String getLoggedInUserFullName() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return "Unknown";

        String principal = authentication.getName(); // username or email
        if (principal == null) return "Unknown";

        // Find user by email or username
        User user = userRepository.findByEmail(principal)
                .orElseGet(() -> userRepository.findByUsername(principal).orElse(null));

        if (user == null) {
            return principal; // fallback to principal if user not found
        }

        // Return full name if available, otherwise fallback to principal
        return (user.getName() != null && !user.getName().isBlank())
                ? user.getName()
                : principal;
    }

    // Save supplier change history (create, update, delete actions)
    private void saveHistory(Supplier oldSupplier, Supplier newSupplier, String action, String changedBy) {
        try {
            SupplierHistory history = SupplierHistory.builder()
                    .supplierId(newSupplier != null ? newSupplier.getId() : oldSupplier.getId())
                    .action(action)
                    .oldData(oldSupplier != null ? objectMapper.writeValueAsString(oldSupplier) : null)
                    .newData(newSupplier != null ? objectMapper.writeValueAsString(newSupplier) : null)
                    .changedBy(changedBy)
                    .changedAt(LocalDateTime.now())
                    .build();
            supplierHistoryRepository.save(history);
        } catch (Exception e) {
            logger.error("Error while saving supplier history", e);
        }
    }

    // Fetch all suppliers with pagination (latest first)
    @Override
    public Page<SupplierDTO> getAllSuppliers(Pageable pageable) {
        logger.info("Fetching suppliers with pagination");

        // Sort suppliers in descending order by ID
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("id").descending()
        );

        return supplierRepository.findAll(sortedPageable)
                .map(this::mapToDTO);
    }

    // Fetch a single supplier by ID
    @Override
    public SupplierDTO getSupplierById(Long id) {
        logger.info("Get supplier by id: {}", id);
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found with id " + id));
        return mapToDTO(supplier);
    }

    // Create a new supplier and save history
    @Override
    public SupplierDTO createSupplier(SupplierDTO supplierDTO) {
        logger.info("Create supplier with id: {}", supplierDTO.getId());

        // Validate email uniqueness before creation
        if (supplierRepository.existsByEmail(supplierDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists!");
        }

        // Convert DTO to entity and save supplier
        Supplier supplier = mapToEntity(supplierDTO);
        Supplier savedSupplier = supplierRepository.save(supplier);

        // Log creation in history table
        saveHistory(null, savedSupplier, "CREATED", getLoggedInUserFullName());

        return mapToDTO(savedSupplier);
    }

    // Update supplier details and record the change in history
    @Override
    public SupplierDTO updateSupplier(Long id, SupplierDTO supplierDTO) {
        logger.info("Update supplier with id: {}", id);

        Supplier existingSupplier = supplierRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found with id " + id));

        // Create a copy of existing supplier for history logging
        Supplier oldCopy = objectMapper.convertValue(existingSupplier, Supplier.class);

        // Update supplier fields
        existingSupplier.setName(supplierDTO.getName());
        existingSupplier.setContact(supplierDTO.getContact());
        existingSupplier.setEmail(supplierDTO.getEmail());
        existingSupplier.setPhone(supplierDTO.getPhone());

        Supplier updatedSupplier = supplierRepository.save(existingSupplier);

        // Save update action in history
        saveHistory(oldCopy, updatedSupplier, "UPDATED", getLoggedInUserFullName());

        return mapToDTO(updatedSupplier);
    }

    // Delete supplier and log the deletion in history
    @Override
    public void deleteSupplier(Long id) {
        logger.info("Delete supplier with id: {}", id);

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found with id " + id));

        // Save deletion record in history
        saveHistory(supplier, null, "DELETED", getLoggedInUserFullName());

        // Delete supplier from repository
        supplierRepository.delete(supplier);

        logger.info("Successfully deleted supplier with id: {}", id);
    }

    // Fetch supplier history with pagination (latest first)
    @Override
    public Page<SupplierHistory> getAllSupplierHistory(Pageable pageable) {
        logger.info("Fetching supplier history with pagination (latest first)");

        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("changedAt").descending()
        );

        return supplierHistoryRepository.findAll(sortedPageable);
    }

    // Convert Supplier entity to DTO
    private SupplierDTO mapToDTO(Supplier supplier) {
        return SupplierDTO.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .contact(supplier.getContact())
                .email(supplier.getEmail())
                .phone(supplier.getPhone())
                .build();
    }

    // Convert SupplierDTO to Entity
    private Supplier mapToEntity(SupplierDTO dto) {
        return Supplier.builder()
                .id(dto.getId())
                .name(dto.getName())
                .contact(dto.getContact())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .build();
    }
}
