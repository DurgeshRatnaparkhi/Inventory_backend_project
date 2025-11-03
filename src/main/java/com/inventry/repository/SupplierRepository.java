package com.inventry.repository;

import com.inventry.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * SupplierRepository provides CRUD operations for the Supplier entity.
 *
 * Extends JpaRepository to automatically gain standard methods such as:
 * - save() → to create or update a supplier
 * - findById() → to fetch a supplier by its ID
 * - findAll() → to retrieve all suppliers
 * - deleteById() → to remove a supplier by ID
 *
 * Custom Query Methods:
 * - existsByEmail(String email): Checks if a supplier with the given email already exists.
 * - findByName(String name): Finds a supplier based on its name.
 *
 * Spring Data JPA automatically generates the implementation at runtime.
 */
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    boolean existsByEmail(String email);
    Supplier findByName(String name);
}
