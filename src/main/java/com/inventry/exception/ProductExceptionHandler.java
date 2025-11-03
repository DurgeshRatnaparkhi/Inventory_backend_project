package com.inventry.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice // ✅ Handles exceptions globally for Product-related errors
public class ProductExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class) // ✅ Catch ProductNotFoundException
    public ResponseEntity<Map<String, String>> handleProductNotFound(ProductNotFoundException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage()); // ✅ Return custom error message
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND); // ✅ Respond with 404 status
    }
}
