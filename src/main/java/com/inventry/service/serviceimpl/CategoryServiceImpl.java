package com.inventry.service.serviceimpl;

import com.inventry.dto.CategoryDto;
import com.inventry.exception.CategoryNotFoundException;
import com.inventry.model.Category;
import com.inventry.repository.CategoryRepository;
import com.inventry.service.CategoryService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final Logger logger = LogManager.getLogger(CategoryServiceImpl.class);
    private static final String CATEGORY_NOT_FOUND_MSG = "Category not found with ID: {}";

    private final CategoryRepository categoryRepository;

    // Constructor injection for CategoryRepository
    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public CategoryDto addCategory(CategoryDto dto) {
        // Log the attempt to add a new category
        logger.info("Adding new category: {}", dto.getName());

        // Convert DTO to Entity
        Category category = new Category();
        category.setName(dto.getName());

        // Save the new category in the database
        Category saved = categoryRepository.save(category);

        // Set the generated ID back to DTO for response
        dto.setId(saved.getId());

        // Log successful save
        logger.debug("Category saved with ID: {}", saved.getId());
        return dto;
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        // Log the fetching of all categories
        logger.info("Fetching all categories");

        // Retrieve all categories and map them to DTOs
        return categoryRepository.findAll()
                .stream()
                .map(cat -> new CategoryDto(cat.getId(), cat.getName()))
                .toList();
    }

    @Override
    public CategoryDto getCategoryById(Long id) {
        // Log the attempt to fetch a specific category by ID
        logger.info("Fetching category by ID: {}", id);

        // Find category or throw exception if not found
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error(CATEGORY_NOT_FOUND_MSG, id);
                    return new CategoryNotFoundException(id);
                });

        // Return category details as DTO
        return new CategoryDto(category.getId(), category.getName());
    }

    @Override
    public CategoryDto updateCategory(Long id, CategoryDto dto) {
        // Log the attempt to update a specific category
        logger.info("Updating category with ID: {}", id);

        // Find existing category or throw exception if not found
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error(CATEGORY_NOT_FOUND_MSG, id);
                    return new CategoryNotFoundException(id);
                });

        // Update category name
        existing.setName(dto.getName());

        // Save updated category in the database
        Category updated = categoryRepository.save(existing);

        // Log successful update
        logger.debug("Category updated: {}", updated.getName());

        // Return updated category details as DTO
        return new CategoryDto(updated.getId(), updated.getName());
    }

    @Override
    public void deleteCategory(Long id) {
        // Log the attempt to delete a category
        logger.info("Deleting category with ID: {}", id);

        // Find existing category or throw exception if not found
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error(CATEGORY_NOT_FOUND_MSG, id);
                    return new CategoryNotFoundException(id);
                });

        // Delete category from the database
        categoryRepository.delete(existing);

        // Log successful deletion
        logger.info("Category deleted successfully: {}", id);
    }
}
