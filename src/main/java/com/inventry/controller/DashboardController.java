package com.inventry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller that manages different dashboard views based on user roles.
 * Provides separate endpoints for Admin and User dashboards with role-based access control.
 */
@RestController
@RequestMapping("/dashboard") // Base URL for all dashboard endpoints
@Tag(
        name = "Dashboard Management",
        description = "APIs for accessing role-based dashboards (Admin and User). " +
                "Each endpoint is secured using role-based authorization."
)
public class DashboardController {

    // ========================= ADMIN DASHBOARD =========================
    /**
     * Displays the Admin Dashboard.
     * Accessible only to users with the ADMIN role.
     *
     * @return Welcome message for Admin dashboard
     */
    @Operation(
            summary = "Access Admin Dashboard",
            description = "Provides access to the Admin Dashboard for users with ADMIN role only."
    )

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')") // Restricts access to ADMIN role
    public String adminDashboard() {
        return "Welcome to Admin Dashboard!";
    }

    // ========================= USER DASHBOARD =========================
    /**
     * Displays the User Dashboard.
     * Accessible only to users with the USER role.
     *
     * @return Welcome message for User dashboard
     */
    @Operation(
            summary = "Access User Dashboard",
            description = "Provides access to the User Dashboard for users with USER role only."
    )

    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')") // Restricts access to USER role
    public String userDashboard() {
        return "Welcome to User Dashboard!";
    }
}
