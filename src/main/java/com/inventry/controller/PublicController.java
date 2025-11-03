package com.inventry.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController // Marks this class as a REST controller
@RequestMapping("/api/public") //  Base URL for public endpoints
@Tag(
        name = "Public Controller",
        description = "Handles public API endpoints that do not require authentication. " +
                "Useful for testing and open access functionality."
)
public class PublicController {

    //  Public GET endpoint returning a hello message
    @Operation(
            summary = "Public Hello Endpoint",
            description = "This public API endpoint returns a simple 'Hello World (public)' message. " +
                    "It can be accessed without authentication."
    )

    @GetMapping("/hello")
    public String hello() {
        return "Hello World (public)";
    }
}
