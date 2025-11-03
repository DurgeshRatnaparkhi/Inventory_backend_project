package com.inventry.exception;

// ✅ Custom exception for handling bad request scenarios (HTTP 400)
public class BadRequestException extends RuntimeException {

    // Constructor to pass custom error message
    public BadRequestException(String message) {
        super(message);
    }
}
