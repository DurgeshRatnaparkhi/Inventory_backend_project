package com.inventry.repository;

import com.inventry.model.SalesOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * SalesOrderItemRepository provides CRUD operations for the SalesOrderItem entity.
 *
 * Extends JpaRepository to automatically get built-in methods such as:
 *    - save() → to create or update a sales order item
 *    - findById() → to fetch a sales order item by its ID
 *    - findAll() → to retrieve all sales order items
 *    - deleteById() → to remove a sales order item by ID
 *
 * Spring Data JPA automatically generates the implementation at runtime.
 * Additional custom query methods can be added here if needed in the future.
 */
public interface SalesOrderItemRepository extends JpaRepository<SalesOrderItem, Long> {
}
