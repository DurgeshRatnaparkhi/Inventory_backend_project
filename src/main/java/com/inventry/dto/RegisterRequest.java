package com.inventry.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for user registration requests.
 * Includes validation for name, email, and password.
 */
@Data
public class RegisterRequest {

    /**
     * Name must not be blank
     * At least 4 characters
     * Allows alphabets and spaces
     */
    @NotBlank(message = "Name is required")
    @Size(min = 4, message = "Name must be at least 4 characters")
    private String name;

    /**
     * Email must not be blank and must be valid
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    /**
     * Password must not be blank and at least 6 characters
     */
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    // If you want stronger password rules, uncomment below
    // @Pattern(
    //     regexp = "^(?=.[a-z])(?=.[A-Z])(?=.\\d)(?=.[@$!%?&])[A-Za-z\\d@$!%?&]{8,}$",
    //     message = "Password must include uppercase, lowercase, digit, and special character"
    // )
    private String password;
    private Long warehouseId;
}