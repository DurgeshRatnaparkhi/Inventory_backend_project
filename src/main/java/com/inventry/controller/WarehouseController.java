package com.inventry.controller;

import com.inventry.mapper.WarehouseMapper;
import com.inventry.dto.*;
import com.inventry.model.User;
import com.inventry.model.Warehouse;
import com.inventry.repository.UserRepository;
import com.inventry.service.WarehouseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;
/**
 * WarehouseController handles all REST endpoints related to Warehouse management.
 * It supports CRUD operations and warehouse filtering for ADMINs,
 * and provides restricted access to managers for viewing only their assigned warehouses.
 */
@RestController
@RequestMapping("/api/warehouses")
@CrossOrigin(origins = "*")
@Tag(name = "Warehouse Management", description = "APIs for managing warehouse information (Admin & Manager)")
public class WarehouseController {
    // Injecting required service and repository dependencies
    private final WarehouseService warehouseService;
    private final UserRepository userRepository;
    // Constructor-based dependency injection (preferred for immutability)
    public WarehouseController(WarehouseService warehouseService, UserRepository userRepository) {
        this.warehouseService = warehouseService;
        this.userRepository = userRepository;
    }
    //  GET ALL OR FILTER WAREHOUSES

    @Operation(
            summary = "Get all warehouses",
            description = "Fetch all warehouses or filter by city, state, or location. Only accessible by ADMIN users."
    )

    /**
     * Get all warehouses with optional filters (city, state, location).
     * Accessible only to ADMIN users.
     * Supports pagination and mapping to DTOs.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<WarehouseDto>> getAllOrFilter(
            @Parameter(description = "Filter by city name") @RequestParam(value = "city", required = false) String city,
            @Parameter(description = "Filter by state name") @RequestParam(value = "state", required = false) String state,
            @Parameter(description = "Filter by location") @RequestParam(value = "location", required = false) String location,
            Pageable pageable) {

        // Calls the warehouse service to apply filtering and pagination
        Page<WarehouseDto> warehouses = warehouseService.filter(
                        Optional.ofNullable(city),
                        Optional.ofNullable(state),
                        Optional.ofNullable(location),
                        pageable
                )
                // Maps the Warehouse entities to DTOs for response
                .map(WarehouseMapper::toDto);

        return ResponseEntity.ok(warehouses);
    }

    //  GET WAREHOUSE BY ID
    @Operation(
            summary = "Get warehouse by ID",
            description = "Retrieve detailed information of a specific warehouse by its ID. Only ADMIN can access this."
    )

    /**
     * Fetch a single warehouse by its ID.
     * Accessible only to ADMIN users.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<WarehouseDto> getById(
            @Parameter(description = "Warehouse ID to fetch") @PathVariable("id") Long id) {

        // Retrieve the warehouse entity using service
        Warehouse warehouse = warehouseService.getById(id);

        // Convert entity to DTO before returning
        return ResponseEntity.ok(WarehouseMapper.toDto(warehouse));
    }

    //  CREATE NEW WAREHOUSE
    @Operation(
            summary = "Create new warehouse",
            description = "Add a new warehouse entry to the system. Only accessible by ADMIN users."
    )

    /**
     * Create a new warehouse entry.
     * Accessible only to ADMIN users.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<WarehouseDto> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Warehouse creation request body"
            )
            @RequestBody CreateWarehouseRequestDto requestDto) {
        // Convert DTO to entity using mapper
        Warehouse saved = warehouseService.create(WarehouseMapper.fromCreateDto(requestDto));
        // Return 201 Created response with URI of the new resource
        return ResponseEntity
                .created(URI.create("/api/warehouses/" + saved.getId()))
                .body(WarehouseMapper.toDto(saved));
    }


    // UPDATE WAREHOUSE
    @Operation(
            summary = "Update existing warehouse",
            description = "Update details of an existing warehouse by ID. Only accessible by ADMIN users."
    )

    /**
     * Update an existing warehouse's details.
     * Accessible only to ADMIN users.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<WarehouseDto> update(
            @Parameter(description = "Warehouse ID to update") @PathVariable("id") Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated warehouse details"
            )
            @RequestBody UpdateWarehouseRequestDto requestDto) {
        // Fetch existing warehouse entity
        Warehouse existing = warehouseService.getById(id);

        // Apply updates from request DTO to entity
        WarehouseMapper.updateEntity(existing, requestDto);

        // Save updated entity
        Warehouse updated = warehouseService.update(id, existing);

// Return updated warehouse as DTO
        return ResponseEntity.ok(WarehouseMapper.toDto(updated));
    }


    //  DELETE WAREHOUSE

    @Operation(
            summary = "Delete warehouse",
            description = "Remove a warehouse from the system by ID. Only accessible by ADMIN users."
    )

    /**
     * Delete a warehouse by ID.
     * Accessible only to ADMIN users.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Warehouse ID to delete") @PathVariable("id") Long id) {
       // Delegate deletion to the service layer
        warehouseService.delete(id);
        // Return HTTP 204 (No Content) after successful deletion
        return ResponseEntity.noContent().build();
    }


    // GET MANAGER’S ASSIGNED WAREHOUSES

    @Operation(
            summary = "Get my warehouses (Manager)",
            description = "Fetch all warehouses assigned to the currently logged-in manager. Uses JWT authentication."
    )

    /**
     * Fetch all warehouses assigned to the currently authenticated MANAGER.
     * Uses Spring Security's Authentication object to identify the logged-in user.
     * Supports pagination.
     */
    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping("/my-warehouses")
    public ResponseEntity<Page<WarehouseDto>> getMyWarehouses(
            Authentication authentication,
            Pageable pageable) {

// Extract logged-in username (email or username) from the authentication token
        String loginName = authentication.getName();

        // Try to find the user by email or username
        User manager = userRepository.findByEmail(loginName)
                .or(() -> userRepository.findByUsername(loginName))
                .orElseThrow(() -> new RuntimeException("Manager not found for user: " + loginName));

// Retrieve warehouses assigned to this manager and map them to DTOs
        Page<WarehouseDto> myWarehouses = warehouseService
                .getWarehousesByManager(manager.getId(), pageable)
                .map(WarehouseMapper::toDto);

// Return paginated response
        return ResponseEntity.ok(myWarehouses);
    }
}
