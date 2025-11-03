package com.inventry.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data //  Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class ResetPasswordRequest {

    @NotBlank(message = "Email is required") //  Email must not be blank
    @Email(message = "Invalid email format") //  Must be a valid email format
    private String email;

    @NotBlank(message = "OTP is required") //  OTP must not be blank
    private String otp;

    @NotBlank(message = "New password is required") //  Password must not be blank
    @Size(min = 8, message = "Password must be at least 8 characters long") //  Minimum 8 characters
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$",
            message = "Password must include uppercase, lowercase, number, and special character" //  Must have upper, lower, number, special char
    )
    private String newPassword;
}
