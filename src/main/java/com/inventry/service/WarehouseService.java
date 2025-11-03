package com.inventry.service;

import com.inventry.dto.WarehouseHistoryDto;
import com.inventry.model.Warehouse;
import com.inventry.model.WarehouseHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface WarehouseService {

    // Retrieves all warehouses with pagination applied
    Page<Warehouse> getAll(Pageable pageable);

    // Retrieves a warehouse by its ID
    Warehouse getById(Long id);

    // Creates a new warehouse
    Warehouse create(Warehouse warehouse);

    // Updates an existing warehouse by ID
    Warehouse update(Long id, Warehouse updatedWarehouse);

    // Deletes a warehouse by ID
    void delete(Long id);

    // Filters warehouses by optional city, state, or location with pagination applied
    Page<Warehouse> filter(Optional<String> city, Optional<String> state, Optional<String> location, Pageable pageable);

    // Retrieves all warehouse history entries
    List<WarehouseHistory> getAllWarehouseHistory();

    // Retrieves formatted warehouse history for display purposes
    List<WarehouseHistoryDto> getFormattedHistory();

    // Retrieves all warehouses managed by a specific manager with pagination
    Page<Warehouse> getWarehousesByManager(Long managerId, Pageable pageable);
}
