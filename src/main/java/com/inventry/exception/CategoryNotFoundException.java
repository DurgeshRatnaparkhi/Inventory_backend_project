package com.inventry.exception;

// ✅ Custom exception for handling category not found cases
public class CategoryNotFoundException extends RuntimeException {

    // Constructor when category not found by ID
    public CategoryNotFoundException(Long id) {
        super("Category not found with ID: " + id);
    }

    // Constructor when category not found by custom message
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
