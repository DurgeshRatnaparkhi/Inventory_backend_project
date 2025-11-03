package com.inventry.repository;

import com.inventry.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * CategoryRepository interface provides CRUD operations for the Category entity.
 *
 *  Extends JpaRepository to automatically get common database operations such as:
 *    - save() → to insert or update a category
 *    - findById() → to fetch a category by its ID
 *    - findAll() → to get all categories
 *    - deleteById() → to remove a category by ID
 *
 * Spring Data JPA automatically implements this interface at runtime,
 * so no need to write the implementation manually.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
