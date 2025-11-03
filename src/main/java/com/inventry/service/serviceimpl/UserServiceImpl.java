package com.inventry.service.serviceimpl;

import com.inventry.dto.RegisterRequest;
import com.inventry.dto.UserDto;
import com.inventry.enums.RoleEnum;
import com.inventry.model.Role;
import com.inventry.model.User;
import com.inventry.model.Warehouse;
import com.inventry.repository.RoleRepository;
import com.inventry.repository.UserRepository;
import com.inventry.repository.WarehouseRepository;
import com.inventry.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Logger logger = LogManager.getLogger(UserServiceImpl.class);
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final WarehouseRepository warehouseRepository;
    private final PasswordEncoder passwordEncoder;

    // Convert User entity to UserDto
    private UserDto convertToDto(User user) {
        // Extract role name from user roles
        String roleName = (user.getRoles() != null && !user.getRoles().isEmpty())
                ? String.valueOf(user.getRoles().iterator().next().getName())
                : null;

        // Extract warehouse IDs if the user is a manager
        List<Long> warehouseIds = user.getWarehouses() != null
                ? user.getWarehouses().stream().map(w -> w.getId()).toList()
                : Collections.emptyList();

        logger.info("Converted User [{}] to DTO with Role [{}] and Warehouses {}", user.getEmail(), roleName, warehouseIds);

        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                roleName,
                warehouseIds
        );
    }

    // Fetch all users from the database
    @Override
    public List<UserDto> getAllUsers() {
        logger.info("Fetching all users from DB...");
        return userRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Fetch a user by ID
    @Override
    public UserDto getUserById(Long id) {
        logger.info("Looking up user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("User not found with ID: {}", id);
                    return new EntityNotFoundException("User not found with id: " + id);
                });
        return convertToDto(user);
    }

    // Create a new user
    @Override
    public UserDto createUser(User user) {
        logger.info("Saving new user: {}", user.getEmail());

        // Ensure roles are mutable before saving
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            user.setRoles(new HashSet<>(user.getRoles()));
        }

        return convertToDto(userRepository.save(user));
    }

    // Update existing user details
    @Override
    public UserDto updateUser(Long id, User user) {
        logger.info("Updating user ID: {}", id);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Cannot update. User not found with ID: {}", id);
                    return new EntityNotFoundException("User not found with id: " + id);
                });

        // Update user fields
        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setUsername(user.getUsername());

        // Update roles if provided
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            existingUser.setRoles(new HashSet<>(user.getRoles()));
            logger.info("Updated roles for user: {}", user.getEmail());
        }

        return convertToDto(userRepository.save(existingUser));
    }

    // Delete user by ID
    @Override
    public void deleteUser(Long id) {
        logger.warn("Attempting to delete user with ID: {}", id);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Cannot delete. User not found with ID: {}", id);
                    return new EntityNotFoundException("User not found with id: " + id);
                });
        userRepository.delete(existingUser);
        logger.info("Successfully deleted user with ID: {}", id);
    }

    // Register a new manager and assign to a warehouse
    @Override
    public String registerManager(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return "Email already exists!";
        }

        // Find or create the manager role
        Role role = roleRepository.findByName(RoleEnum.ROLE_MANAGER)
                .orElseGet(() -> roleRepository.save(new Role(null, RoleEnum.ROLE_MANAGER)));

        // Create manager user entity
        User manager = new User();
        manager.setName(request.getName());
        manager.setEmail(request.getEmail());
        manager.setUsername(request.getEmail());
        manager.setPassword(passwordEncoder.encode(request.getPassword()));
        manager.setRoles(Set.of(role));
        userRepository.save(manager);

        // Assign manager to warehouse if provided
        if (request.getWarehouseId() != null) {
            Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                    .orElseThrow(() -> new EntityNotFoundException("Warehouse not found with ID: " + request.getWarehouseId()));
            warehouse.setManager(manager);
            warehouseRepository.save(warehouse);
        }

        return "Manager registered successfully and warehouse assigned!";
    }
}
