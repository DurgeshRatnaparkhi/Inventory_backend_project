package com.inventry.repository;

import com.inventry.enums.RoleEnum;
import com.inventry.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * RoleRepository provides CRUD operations for the Role entity.
 *
 *  Extends JpaRepository to automatically gain methods like:
 *    - save() → to create or update a role
 *    - findById() → to fetch a role by its ID
 *    - findAll() → to list all roles
 *    - deleteById() → to delete a role by ID
 *
 *  Custom Query Methods:
 *    - findByName(RoleEnum name): Retrieves a role based on its enum name.
 *      Returns an Optional to handle cases where the role may not exist.
 *    - existsByName(RoleEnum name): Checks if a role with the specified enum name already exists.
 *
 * Spring Data JPA automatically provides the implementation at runtime.
 */
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleEnum name);
    boolean existsByName(RoleEnum name);
}
