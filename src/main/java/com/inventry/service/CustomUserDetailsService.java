package com.inventry.service;

import com.inventry.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Custom service interface for handling user authentication and account operations.
 * Extends functionality beyond Spring Security's UserDetailsService.
 */
public interface CustomUserDetailsService {

    /** Loads user details by username (used by Spring Security during authentication). */
    UserDetails loadUserByUsername(String username) throws UsernameNotFoundException;

    /** Finds a user entity by email. */
    User findByEmail(String email);

    /** Generates a one-time password (OTP) and sends it to the user via email. */
    void generateOtpAndSend(String email);

    /** Verifies the provided OTP for a given email. */
    boolean verifyOtp(String email, String otp);

    /** Resets the password for a user identified by email. */
    void resetPassword(String email, String newPassword);
}

