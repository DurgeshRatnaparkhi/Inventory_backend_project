package com.inventry.controller;

import com.inventry.dto.CategoryDto;
import com.inventry.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsible for managing product categories.
 * Supports creation, updating, deletion, and retrieval of categories.
 * Accessible based on user roles.
 */
@RestController
@RequestMapping("/api/categories")
@Tag(
        name = "Category Management",
        description = "APIs for managing product categories including creation, updating, deletion, and retrieval (Admin & Manager access)"
)
public class CategoryController {

    private static final Logger logger = LogManager.getLogger(CategoryController.class);

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Create a new category.
     * Accessible to ADMIN and MANAGER roles only.
     */
    @Operation(
            summary = "Create New Category",
            description = "Creates a new product category. Only ADMIN and MANAGER roles are authorized to perform this action."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping
    public ResponseEntity<CategoryDto> addCategory(@Valid @RequestBody CategoryDto categoryDto) {
        logger.info("Request to add category: {}", categoryDto.getName());
        CategoryDto created = categoryService.addCategory(categoryDto);
        logger.debug("Category created with ID: {}", created.getId());
        return ResponseEntity.status(201).body(created);
    }

    /**
     * Update an existing category by ID.
     * Accessible to ADMIN and MANAGER roles only.
     */
    @Operation(
            summary = "Update Category by ID",
            description = "Provide the **Category ID** to update an existing product category. Only ADMIN and MANAGER roles can perform this action."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(
            @Parameter(description = "Category ID to update", required = true)
            @PathVariable Long id,
            @Valid @RequestBody CategoryDto categoryDto) {
        logger.info("Request to update category with ID: {}", id);
        CategoryDto updated = categoryService.updateCategory(id, categoryDto);
        logger.debug("Category updated successfully: {}", updated.getName());
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete a category by ID.
     * Accessible to ADMIN and MANAGER roles only.
     */
    @Operation(
            summary = "Delete Category by ID",
            description = "Provide the **Category ID** to delete a product category. Only ADMIN and MANAGER roles can perform this action."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "Category ID to delete", required = true)
            @PathVariable Long id) {
        logger.info("Request to delete category with ID: {}", id);
        categoryService.deleteCategory(id);
        logger.info("Category deleted successfully: {}", id);
        return ResponseEntity.ok().build();
    }

    /**
     * Retrieve all categories.
     * Accessible to all roles.
     */
    @Operation(
            summary = "Fetch All Categories",
            description = "Retrieves all product categories available in the system. Accessible to ADMIN, MANAGER, SALES, AUDITOR, and CUSTOMER roles."
    )

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'AUDITOR', 'CUSTOMER')")
    @GetMapping
    public ResponseEntity<List<CategoryDto>> listAllCategories() {
        logger.info("Fetching all categories");
        List<CategoryDto> list = categoryService.getAllCategories();
        logger.debug("Fetched {} categories", list.size());
        return ResponseEntity.ok(list);
    }
}
