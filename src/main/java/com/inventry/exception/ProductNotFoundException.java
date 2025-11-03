package com.inventry.exception;

// Custom exception for handling product not found cases
public class ProductNotFoundException extends RuntimeException {

    // Constructor when product not found by ID
    public ProductNotFoundException(Long id) {
        super("Product not found with ID: " + id);
    }

    // Constructor when product not found by custom message
    public ProductNotFoundException(String message) {
        super(message);
    }
}
