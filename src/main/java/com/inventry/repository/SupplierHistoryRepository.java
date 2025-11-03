package com.inventry.repository;

import com.inventry.model.SupplierHistory;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * SupplierHistoryRepository provides CRUD operations for the SupplierHistory entity.
 *
 * Extends JpaRepository to automatically gain methods such as:
 * - save() → to create or update a supplier history record
 * - findById() → to fetch a record by its ID
 * - findAll() → to retrieve all supplier history records
 * - deleteById() → to remove a supplier history record by ID
 *
 * Spring Data JPA automatically generates the implementation at runtime.
 * Additional custom query methods can be added here if needed in the future.
 */
public interface SupplierHistoryRepository extends JpaRepository<SupplierHistory, Long> {
}
