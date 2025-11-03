package com.inventry.service.serviceimpl;

import com.inventry.model.User;
import com.inventry.repository.UserRepository;
import com.inventry.service.CustomUserDetailsService;
import com.inventry.service.EmailService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Implementation of CustomUserDetailsService and Spring Security's UserDetailsService.
 * Handles user authentication, OTP generation, verification, and password reset.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService, CustomUserDetailsService {

    private final UserRepository userRepository;   // Repository for user persistence
    private final EmailService emailService;       // Email service for OTP
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final Random random = new Random();

    //  Constructor-based dependency injection
    public UserDetailsServiceImpl(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    /** Loads user by username for Spring Security authentication. */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        //  Roles always prefixed with ROLE_
        var authorities = user.getRoles().stream()
                .map(role -> {
                    String roleName = role.getName().name(); // Example: ADMIN, MANAGER
                    if (!roleName.startsWith("ROLE_")) {
                        roleName = "ROLE_" + roleName;
                    }
                    return new SimpleGrantedAuthority(roleName);
                })
                .collect(Collectors.toList());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }

    /** Finds a user by email, throws exception if not found. */
    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    /** Generates a 6-digit OTP, saves it with expiry, and sends it to the user's email. */
    @Override
    public void generateOtpAndSend(String email) {
        User user = findByEmail(email);
        String otp = String.valueOf(100000 + random.nextInt(900000)); // Generate 6-digit OTP
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5)); // OTP valid for 5 minutes
        userRepository.save(user);

        emailService.sendOtpEmail(email, otp); // Send OTP via email
    }

    /** Verifies OTP by checking value and expiry time. */
    @Override
    public boolean verifyOtp(String email, String otp) {
        User user = findByEmail(email);
        return user.getOtp() != null &&
                user.getOtp().equals(otp) &&
                user.getOtpExpiry() != null &&
                user.getOtpExpiry().isAfter(LocalDateTime.now());
    }

    /** Resets password after successful OTP verification and clears OTP fields. */
    @Override
    public void resetPassword(String email, String newPassword) {
        User user = findByEmail(email);
        user.setPassword(passwordEncoder.encode(newPassword)); // Encrypt new password
        user.setOtp(null); // Clear used OTP
        user.setOtpExpiry(null); // Clear OTP expiry
        userRepository.save(user);
    }
}
