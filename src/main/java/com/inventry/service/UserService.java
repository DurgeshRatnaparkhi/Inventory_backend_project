package com.inventry.service;

import com.inventry.dto.RegisterRequest;
import com.inventry.dto.UserDto;
import com.inventry.model.User;

import java.util.List;

public interface UserService {

    // ========================= GET ALL USERS =========================
    // Retrieves a list of all users
    List<UserDto> getAllUsers();

    // ========================= GET USER BY ID =========================
    // Retrieves a user by their ID
    UserDto getUserById(Long id);

    // ========================= CREATE USER =========================
    // Creates a new user
    UserDto createUser(User user);

    // ========================= UPDATE USER =========================
    // Updates an existing user by ID
    UserDto updateUser(Long id, User user);

    // ========================= DELETE USER =========================
    // Deletes a user by ID
    void deleteUser(Long id);

    // ========================= REGISTER MANAGER =========================
    // Registers a new manager and optionally assigns a warehouse
    String registerManager(RegisterRequest request);
}
