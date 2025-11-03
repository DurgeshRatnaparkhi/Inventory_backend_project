package com.inventry.controller;

import com.inventry.config.JwtTokenProvider;
import com.inventry.dto.*;
import com.inventry.enums.RoleEnum;
import com.inventry.model.Role;
import com.inventry.model.User;
import com.inventry.repository.RoleRepository;
import com.inventry.repository.UserRepository;
import com.inventry.repository.WarehouseRepository;
import com.inventry.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Controller responsible for handling user authentication and registration.
 * Includes endpoints for login, registration, fetching, updating, and deleting users.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(
        name = "Authentication Management",
        description = "APIs for managing user authentication, registration, role assignments, and user details (Admin & System Access)"
)
public class AuthController {

    private static final Logger logger = LogManager.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final WarehouseRepository warehouseRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider tokenProvider,
                          UserRepository userRepository,
                          RoleRepository roleRepository,
                          UserService userService,
                          WarehouseRepository warehouseRepository,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.warehouseRepository = warehouseRepository;
    }

    // LOGIN

    @Operation(summary = "User Login", description = "Authenticates the user with their email/username and password. Returns a JWT token upon successful authentication.")

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        String token = tokenProvider.generateToken(authentication);
        User user = userRepository.findByUsername(loginRequest.getUsername()).orElseThrow();

        String roleName = user.getRoles().stream()
                .findFirst()
                .map(role -> role.getName().name().replace("ROLE_", ""))
                .orElse("USER");

        logger.info("LOGIN SUCCESS: {} [{}]", user.getEmail(), roleName);

        return ResponseEntity.ok(
                new AuthResponse(token, user.getId(), roleName, user.getName(), user.getEmail())
        );
    }


    // REGISTRATION ENDPOINTS

    @Operation(summary = "Register Admin", description = "Registers a new Admin user account. Only authorized users can access this endpoint.")

    @PostMapping("/register-admin")
    public ResponseEntity<String> registerAdmin(@Valid @RequestBody RegisterRequest request) {
        return registerUserWithRole(request, RoleEnum.ROLE_ADMIN);
    }

    @Operation(summary = "Register Sales", description = "Registers a new Sales user account with sales role access.")

    @PostMapping("/register-sales")
    public ResponseEntity<String> registerSales(@Valid @RequestBody RegisterRequest request) {
        return registerUserWithRole(request, RoleEnum.ROLE_SALES);
    }

    @Operation(summary = "Register Manager", description = "Registers a new Manager user and allows assignment of specific warehouses.")

    @PostMapping("/register-manager")
    public ResponseEntity<String> registerManager(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(userService.registerManager(request));
    }

    @Operation(summary = "Register Auditor", description = "Registers a new Auditor user account.")

    @PostMapping("/register-auditor")
    public ResponseEntity<String> registerAuditor(@Valid @RequestBody RegisterRequest request) {
        return registerUserWithRole(request, RoleEnum.ROLE_AUDITOR);
    }

    @Operation(summary = "Register Customer", description = "Registers a new Customer user account for external system access.")

    @PostMapping("/register-customer")
    public ResponseEntity<String> registerCustomer(@Valid @RequestBody RegisterRequest request) {
        return registerUserWithRole(request, RoleEnum.ROLE_CUSTOMER);
    }

    @Operation(summary = "Register User", description = "Registers a general user account with default USER role.")

    @PostMapping("/register-user")
    public ResponseEntity<String> registerUser(@Valid @RequestBody RegisterRequest request) {
        return registerUserWithRole(request, RoleEnum.ROLE_USER);
    }


    // CURRENT USER DETAILS

    @Operation(summary = "Get Current User", description = "Fetches the details of the currently authenticated user, including assigned role and warehouse IDs.")

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username).orElseThrow();

        String role = user.getRoles().stream()
                .findFirst()
                .map(r -> r.getName().name().replace("ROLE_", ""))
                .orElse("USER");

        List<Long> warehouseIds = warehouseRepository.findByManagerId(user.getId(), Pageable.unpaged())
                .stream()
                .map(w -> w.getId())
                .toList();

        return ResponseEntity.ok(new UserDto(
                user.getId(), user.getName(), user.getEmail(), role, warehouseIds
        ));
    }


    // ALL USERS

    @Operation(summary = "Fetch All Users", description = "Retrieves a complete list of all registered users along with their roles and assigned warehouses.")

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userRepository.findAll().stream()
                .map(user -> {
                    String role = user.getRoles().stream()
                            .findFirst()
                            .map(r -> r.getName().name().replace("ROLE_", ""))
                            .orElse("USER");

                    List<Long> warehouseIds = warehouseRepository.findByManagerId(user.getId())
                            .stream()
                            .map(w -> w.getId())
                            .toList();

                    return new UserDto(
                            user.getId(),
                            user.getName(),
                            user.getEmail(),
                            role,
                            warehouseIds
                    );
                })
                .toList();

        return ResponseEntity.ok(users);
    }


    // UPDATE USER BY ID

    @Operation(
            summary = "Update User by ID",
            description = "Provide the **User ID** to update user details such as name, email, role, and assigned warehouses."
    )

    @PutMapping("/users/{id}")
    @Transactional
    public ResponseEntity<?> updateUser(
            @Parameter(description = "User ID to update", required = true) @PathVariable Long id,
            @RequestBody UserDto userDto) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));

            boolean wasManager = user.getRoles()
                    .stream()
                    .anyMatch(r -> r.getName() == RoleEnum.ROLE_MANAGER);

            user.setName(userDto.getName());
            user.setEmail(userDto.getEmail());
            user.setUsername(userDto.getEmail());

            boolean nowManager = false;

            if (userDto.getRole() != null && !userDto.getRole().isBlank()) {
                String roleStr = userDto.getRole().toUpperCase().startsWith("ROLE_")
                        ? userDto.getRole().toUpperCase()
                        : "ROLE_" + userDto.getRole().toUpperCase();

                RoleEnum newRole = RoleEnum.valueOf(roleStr);
                Role role = roleRepository.findByName(newRole)
                        .orElseThrow(() -> new RuntimeException("Role not found: " + newRole));

                user.setRoles(new HashSet<>(List.of(role)));
                nowManager = newRole == RoleEnum.ROLE_MANAGER;
            }

            if (wasManager && !nowManager) {
                warehouseRepository.updateManagerToNull(user.getId());
                logger.info("Unassigned warehouses from previous manager: {}", user.getEmail());
            } else if (nowManager && userDto.getWarehouseIds() != null) {
                warehouseRepository.assignManagerToWarehouses(user.getId(), userDto.getWarehouseIds());
                logger.info("Assigned warehouses to manager: {}", user.getEmail());
            }

            userRepository.save(user);
            logger.info("UPDATE SUCCESS: {} [{}]", user.getEmail(), userDto.getRole());

            return ResponseEntity.ok(new UserDto(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    userDto.getRole(),
                    userDto.getWarehouseIds()
            ));
        } catch (Exception e) {
            logger.error("UPDATE FAILED: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }


    // DELETE USER BY ID

    @Operation(
            summary = "Delete User by ID",
            description = "Provide the **User ID** to permanently delete a user account. If the user is a Manager, their assigned warehouses will be automatically unassigned."
    )

    @DeleteMapping("/users/{id}")
    @Transactional
    public ResponseEntity<?> deleteUser(
            @Parameter(description = "User ID to delete", required = true) @PathVariable Long id) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));

            boolean isManager = user.getRoles()
                    .stream()
                    .anyMatch(r -> r.getName() == RoleEnum.ROLE_MANAGER);

            if (isManager) {
                warehouseRepository.updateManagerToNull(user.getId());
                logger.info("Unassigned warehouses from manager: {}", user.getEmail());
            }

            userRepository.delete(user);
            logger.info("DELETE SUCCESS: {}", user.getEmail());

            return ResponseEntity.ok(Map.of("message", "User deleted successfully!"));
        } catch (Exception e) {
            logger.error("DELETE FAILED: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }


    // HELPER METHOD

    @Operation(summary = "Helper: Register User With Role", description = "Internal helper method used to register users with specific roles.")
    private ResponseEntity<String> registerUserWithRole(RegisterRequest request, RoleEnum roleEnum) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            logger.warn("REGISTRATION FAILED: Email already exists - {}", request.getEmail());
            return ResponseEntity.badRequest().body("Email already exists!");
        }

        Role role = roleRepository.findByName(roleEnum)
                .orElseGet(() -> roleRepository.save(new Role(null, roleEnum)));

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setUsername(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(role));
        userRepository.save(user);

        logger.info("REGISTRATION SUCCESS: {} with role {}", request.getEmail(), roleEnum.name());

        return ResponseEntity.ok("Registration successful!");
    }
}
