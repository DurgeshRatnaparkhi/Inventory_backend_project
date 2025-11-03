package com.inventry.controller;

import com.inventry.dto.UserDto;
import com.inventry.model.User;
import com.inventry.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.List;

/**
 * UserController exposes REST API endpoints for managing users in the system.
 * It supports CRUD operations (Create, Read, Update, Delete) for User entities.
 * Logging is used to track actions for debugging and audit purposes.
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "APIs for managing user information (Admin & Manager)")
public class UserController {

    // Initializing a logger instance from Log4j for structured logging
    private static final Logger logger = LogManager.getLogger(UserController.class);

    // Injecting the UserService which contains business logic for user management
    @Autowired
    private UserService userService;

    /**
     * Fetch all users in the system.
     * @return List of UserDto objects containing user details
     */
    @Operation(
            summary = "Get all users",
            description = "Retrieve a list of all users present in the system. Accessible by ADMIN and MANAGER roles."
    )

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        logger.info("Fetching all users...");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Retrieve a specific user by their unique ID.
     * @param id - The ID of the user to fetch
     * @return UserDto containing user details if found
     */
    @Operation(
            summary = "Get user by ID",
            description = "Retrieve detailed information of a specific user by their unique ID. Only ADMIN can access this."
    )

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(
            @Parameter(description = "User ID to fetch", required = true)
            @PathVariable Long id) {
        logger.info("Fetching user by ID: {}", id);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    /**
     * Create a new user in the system.
     * @param user - The user entity received in the request body
     * @return UserDto with created user details
     */
    @Operation(
            summary = "Create new user",
            description = "Add a new user record to the system. Requires ADMIN access."
    )

    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @Parameter(description = "User object containing details to be created", required = true)
            @RequestBody User user) {
        logger.info("Creating new user with email: {}", user.getEmail());
        return ResponseEntity.ok(userService.createUser(user));
    }

    /**
     * Update an existing user's details.
     * @param id - The ID of the user to update
     * @param user - Updated user information
     * @return Updated UserDto object
     */
    @Operation(
            summary = "Update existing user",
            description = "Modify details of an existing user by providing the user ID and updated data."
    )

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @Parameter(description = "User ID to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "Updated user details", required = true)
            @RequestBody User user) {
        logger.info("Updating user with ID: {}", id);
        return ResponseEntity.ok(userService.updateUser(id, user));
    }

    /**
     * Delete a user by ID.
     * Logs a warning as user deletions are sensitive actions.
     * @param id - The ID of the user to delete
     * @return HTTP 204 No Content response upon successful deletion
     */
    @Operation(
            summary = "Delete user by ID",
            description = "Delete a specific user record from the system by ID. Only ADMIN can perform this action."
    )

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "User ID to delete", required = true)
            @PathVariable Long id) {
        logger.warn("Deleting user with ID: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build(); // Returns HTTP 204 (No Content)
    }
}
