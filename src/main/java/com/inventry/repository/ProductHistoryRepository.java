package com.inventry.repository;

import com.inventry.model.ProductHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * ProductHistoryRepository provides CRUD operations for the ProductHistory entity.
 *
 *  Extends JpaRepository to automatically gain common database operations such as:
 *    - save() → insert or update product history records
 *    - findById() → fetch a record by its ID
 *    - findAll() → retrieve all product history records
 *    - deleteById() → remove a product history record by ID
 *
 * Spring Data JPA automatically generates the implementation at runtime.
 * Additional custom query methods can be added here if needed in the future.
 */
@Repository
public interface ProductHistoryRepository extends JpaRepository<ProductHistory, Long> {

}
