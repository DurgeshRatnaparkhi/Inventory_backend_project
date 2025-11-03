package com.inventry.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.inventry.dto.SupplierDTO;
import com.inventry.model.SupplierHistory;

public interface SupplierService {

    // ========================= GET SUPPLIERS =========================
    // Retrieves all suppliers with pagination support
    Page<SupplierDTO> getAllSuppliers(Pageable pageable);

    // ========================= GET SUPPLIER BY ID =========================
    // Retrieves a specific supplier by its ID
    SupplierDTO getSupplierById(Long id);

    // ========================= CREATE SUPPLIER =========================
    // Creates a new supplier
    SupplierDTO createSupplier(SupplierDTO supplierDTO);

    // ========================= UPDATE SUPPLIER =========================
    // Updates an existing supplier by ID
    SupplierDTO updateSupplier(Long id, SupplierDTO supplierDTO);

    // ========================= DELETE SUPPLIER =========================
    // Deletes a supplier by ID
    void deleteSupplier(Long id);

    // ========================= GET SUPPLIER HISTORY =========================
    // Retrieves paginated history of all supplier actions
    Page<SupplierHistory> getAllSupplierHistory(Pageable pageable);
}
