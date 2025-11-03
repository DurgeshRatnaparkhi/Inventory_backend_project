package com.inventry.service;

import com.inventry.dto.CategoryDto;
import java.util.List;

public interface CategoryService {

    // Add a new category and return the created DTO
    CategoryDto addCategory(CategoryDto dto);

    // Update an existing category by ID and return the updated DTO
    CategoryDto updateCategory(Long id, CategoryDto dto);

    // Delete a category by ID
    void deleteCategory(Long id);

    // Retrieve all categories as a list of DTOs
    List<CategoryDto> getAllCategories();

    // Retrieve a single category by its ID
    CategoryDto getCategoryById(Long id);
}
