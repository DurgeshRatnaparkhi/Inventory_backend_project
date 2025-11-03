package com.inventry.controller;

import com.inventry.dto.SupplierDTO;
import com.inventry.model.SupplierHistory;
import com.inventry.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
@Tag(name = "Supplier Management", description = "APIs for managing supplier information (Admin & Manager)")
public class SupplierController {

    private static final Logger logger = LogManager.getLogger(SupplierController.class);

    private final SupplierService supplierService;

    //  Get all suppliers (with pagination)
    @Operation(
            summary = "Get all suppliers",
            description = "Retrieve a paginated list of all suppliers in the system. Accessible by ADMIN and MANAGER roles."
    )

    @GetMapping
    public Page<SupplierDTO> getAllSuppliers(
            @Parameter(description = "Page number (starting from 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of records per page", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return supplierService.getAllSuppliers(pageable);
    }

    // Get supplier by ID
    @Operation(
            summary = "Get supplier by ID",
            description = "Retrieve detailed information about a specific supplier by its ID. Only ADMIN can access this."
    )

    @GetMapping("/{id}")
    public ResponseEntity<?> getSupplierById(
            @Parameter(description = "Supplier ID to fetch", required = true)
            @PathVariable Long id) {
        try {
            logger.info("Fetching supplier with id: {}", id);
            SupplierDTO supplier = supplierService.getSupplierById(id);
            return ResponseEntity.ok(supplier);
        } catch (Exception e) {
            logger.error("Error fetching supplier with ID {}", id, e);
            return ResponseEntity.badRequest().body("Error fetching supplier with ID " + id);
        }
    }

    //  Create supplier
    @Operation(
            summary = "Create new supplier",
            description = "Add a new supplier record into the system. Requires ADMIN access."
    )

    @PostMapping
    public ResponseEntity<?> createSupplier(
            @Parameter(description = "Supplier object containing supplier details to create", required = true)
            @RequestBody SupplierDTO supplierDTO) {
        try {
            logger.info("Creating new supplier with id: {}", supplierDTO.getId());
            SupplierDTO savedSupplier = supplierService.createSupplier(supplierDTO);
            return ResponseEntity.ok(savedSupplier);
        } catch (Exception e) {
            logger.error("Error creating supplier", e);
            return ResponseEntity.badRequest().body("Error creating supplier");
        }
    }

    //  Update supplier
    @Operation(
            summary = "Update existing supplier",
            description = "Modify the details of an existing supplier by providing supplier ID and updated information."
    )

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSupplier(
            @Parameter(description = "Supplier ID to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "Updated supplier details", required = true)
            @RequestBody SupplierDTO supplierDTO) {
        try {
            logger.info("Updating supplier with id: {}", id);
            SupplierDTO updatedSupplier = supplierService.updateSupplier(id, supplierDTO);
            return ResponseEntity.ok(updatedSupplier);
        } catch (Exception e) {
            logger.error("Error updating supplier with ID {}", id, e);
            return ResponseEntity.badRequest().body("Error updating supplier with ID " + id);
        }
    }

    //  Delete supplier
    @Operation(
            summary = "Delete supplier by ID",
            description = "Delete a supplier record permanently from the system by its ID. Only ADMIN can perform this action."
    )

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSupplier(
            @Parameter(description = "Supplier ID to delete", required = true)
            @PathVariable Long id) {
        try {
            logger.warn("Deleting supplier with id: {}", id);
            supplierService.deleteSupplier(id);
            return ResponseEntity.ok("Supplier deleted successfully with ID " + id);
        } catch (Exception e) {
            logger.error("Error deleting supplier with ID {}", id, e);
            return ResponseEntity.badRequest().body("Error deleting supplier with ID " + id);
        }
    }

    // Get supplier history (with pagination - latest first)
    @Operation(
            summary = "Get supplier history",
            description = "Retrieve paginated supplier history records sorted by the latest entries first."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved supplier history"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/history")
    public Page<SupplierHistory> getAllSupplierHistory(
            @Parameter(description = "Page number (starting from 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of records per page", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return supplierService.getAllSupplierHistory(pageable);
    }
}
