package com.inventry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController // Marks this class as a REST controller
@RequestMapping("/api/admin") //  Base URL for all admin endpoints
@Tag(name = "Admin Controller", description = "APIs accessible only to users with ADMIN role")
public class AdminController {

    // Simple GET endpoint to test admin access
    @Operation(
            summary = "Admin greeting endpoint",
            description = "Simple endpoint to verify access for users with the ADMIN role."
    )

    @PreAuthorize("hasRole('ADMIN')") //  Only accessible by users with ADMIN role
    @GetMapping("/hello")
    public String helloAdmin() {
        return "Hello Admin!"; // Return a simple greeting message
    }
}
