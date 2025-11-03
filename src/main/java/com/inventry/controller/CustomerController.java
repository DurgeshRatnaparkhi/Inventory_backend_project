package com.inventry.controller;

import com.inventry.model.Customer;
import com.inventry.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller class responsible for handling all customer-related API endpoints.
 * Provides operations to create, update, retrieve, and delete customer data.
 * Accessible primarily to ADMIN and MANAGER roles.
 */
@RestController
@RequestMapping("/api/customers") // Base URL for all customer endpoints
@RequiredArgsConstructor
@Log4j2
@Tag(
        name = "Customer Management",
        description = "APIs for managing customers including creation, updating, retrieval, and deletion. " +
                "Accessible to ADMIN and MANAGER roles."
)
public class CustomerController {

    // ========================= DEPENDENCY INJECTION =========================
    private final CustomerService customerService;

    // ========================= FETCH ALL CUSTOMERS (PAGED) =========================
    @Operation(
            summary = "Fetch All Customers (Paged)",
            description = "Retrieve all customers in paginated format with sorting and page size options."
    )

    @GetMapping("/paged")
    public Page<Customer> getAllPaged(Pageable pageable) {
        log.info("Fetching all customers (paged): page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return customerService.getAllCustomers(pageable);
    }

    // ========================= FETCH ALL CUSTOMERS (NO PAGINATION) =========================
    @Operation(
            summary = "Fetch All Customers",
            description = "Retrieve complete list of all customers without pagination."
    )

    @GetMapping
    public List<Customer> getAll() {
        log.info("Fetching all customers (without pagination)");
        return customerService.getAllCustomers();
    }

    // ========================= FETCH CUSTOMER BY ID =========================
    @Operation(
            summary = "Fetch Customer by ID",
            description = "Retrieve detailed information of a specific customer by their unique ID. Only ADMIN or MANAGER can access this."
    )

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getById(
            @Parameter(description = "Customer ID to fetch", required = true)
            @PathVariable Long id) {
        log.info("Fetching customer with id={}", id);
        return customerService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Customer not found with id={}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // ========================= CREATE NEW CUSTOMER =========================
    @Operation(
            summary = "Create New Customer",
            description = "Add a new customer record to the system with required details such as name, email, and contact information."
    )

    @PostMapping
    public ResponseEntity<Customer> create(
            @Parameter(description = "Customer object containing details for creation", required = true)
            @Valid @RequestBody Customer customer) {
        log.info("Creating new customer: {}", customer.getEmail());
        return ResponseEntity.ok(customerService.createCustomer(customer));
    }

    // ========================= UPDATE EXISTING CUSTOMER =========================
    @Operation(
            summary = "Update Existing Customer",
            description = "Update details of an existing customer identified by their unique ID."
    )

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(
            @Parameter(description = "Customer ID to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "Updated customer object with new details", required = true)
            @Valid @RequestBody Customer customer) {
        log.info("Updating customer id={}", id);
        try {
            return ResponseEntity.ok(customerService.updateCustomer(id, customer));
        } catch (RuntimeException e) {
            log.error("Error updating customer id={}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // ========================= DELETE CUSTOMER =========================
    @Operation(
            summary = "Delete Customer",
            description = "Delete a customer record permanently from the system by their unique ID."
    )

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Customer ID to delete", required = true)
            @PathVariable Long id) {
        log.info("Deleting customer id={}", id);
        try {
            customerService.deleteCustomer(id);
            log.info("Deleted customer id={}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deleting customer id={}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
