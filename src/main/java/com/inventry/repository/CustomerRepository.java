package com.inventry.repository;

import com.inventry.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * CustomerRepository interface provides CRUD operations for the Customer entity.
 *
 *  Extends JpaRepository to leverage built-in JPA methods like:
 *    - save() → to add or update a customer
 *    - findById() → to retrieve a customer by ID
 *    - findAll() → to list all customers
 *    - deleteById() → to remove a customer by ID
 *
 *  Custom Query Method:
 *    - existsByEmail(String email): Checks if a customer with the given email already exists.
 *      Useful for validation during registration or update.
 *
 * Spring Data JPA automatically provides the implementation at runtime.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(String email);
}
