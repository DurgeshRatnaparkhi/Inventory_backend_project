package com.inventry.controller;

import com.inventry.dto.EmailRequest;
import com.inventry.dto.OtpRequest;
import com.inventry.dto.ResetPasswordRequest;
import com.inventry.service.CustomUserDetailsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller class responsible for handling "Forgot Password" operations.
 * This includes sending OTPs, verifying them, and resetting user passwords.
 * These endpoints are typically used in the password recovery flow for users.
 */
@CrossOrigin(
        origins = "http://localhost:4200", // Allow Angular frontend connection
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS}, // Allowed HTTP methods
        allowedHeaders = "*" // Allow all headers
)
@RestController
@RequestMapping("/api/forgot-password")
@Tag(
        name = "Password Recovery Management",
        description = "APIs for handling the 'Forgot Password' process, including sending OTPs, verifying them, and resetting passwords. " +
                "Accessible to all authenticated users or during password recovery flow."
)
public class ForgotPasswordController {

    private static final Logger logger = LogManager.getLogger(ForgotPasswordController.class); // Logger instance

    private final CustomUserDetailsService userService; // Service dependency injection

    // Constructor-based dependency injection for better testability
    public ForgotPasswordController(CustomUserDetailsService userService) {
        this.userService = userService;
    }

    // ========================= SEND OTP =========================
    /**
     * Sends an OTP to the user's registered email address to initiate the password reset process.
     *
     * @param request EmailRequest containing the user's email
     * @return Confirmation message upon successful OTP generation and dispatch
     */
    @Operation(
            summary = "Send OTP to Email",
            description = "Generates and sends a One-Time Password (OTP) to the provided email address for password reset verification."
    )

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestBody EmailRequest request) {
        userService.generateOtpAndSend(request.getEmail());
        logger.info("OTP sent to email: {}", request.getEmail());
        return ResponseEntity.ok("OTP sent to email.");
    }

    // ========================= VERIFY OTP =========================
    /**
     * Verifies the OTP entered by the user against the one sent to their email.
     *
     * @param request OtpRequest containing email and OTP entered by user
     * @return Response indicating whether OTP verification was successful or not
     */
    @Operation(
            summary = "Verify OTP",
            description = "Validates the OTP entered by the user to confirm their identity before allowing password reset."
    )

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody OtpRequest request) {
        boolean isValid = userService.verifyOtp(request.getEmail(), request.getOtp());
        if (isValid) {
            logger.info("OTP verified successfully for email: {}", request.getEmail());
            return ResponseEntity.ok("OTP verified.");
        } else {
            logger.warn("Invalid or expired OTP for email: {}", request.getEmail());
            return ResponseEntity.badRequest().body("Invalid or expired OTP.");
        }
    }

    // ========================= RESET PASSWORD =========================
    /**
     * Resets the user's password after successful OTP verification.
     *
     * @param request ResetPasswordRequest containing email and new password
     * @return Confirmation message upon successful password reset
     */
    @Operation(
            summary = "Reset Password",
            description = "Resets the user's password after OTP verification. This step finalizes the password recovery process."
    )
    
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request.getEmail(), request.getNewPassword());
        logger.info("Password reset successful for email: {}", request.getEmail());
        return ResponseEntity.ok("Password reset successfully.");
    }
}
