package com.inventry.repository;


import com.inventry.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    // Added method to find user by email (used as username/gmail)
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);   //check email uniqueness

    void deleteByEmail(String email);
}
