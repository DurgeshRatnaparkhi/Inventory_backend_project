package com.inventry.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.inventry.exception.UserNotFoundException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class UserExceptionHandler {

    @ExceptionHandler(com.inventry.exception.UserNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUserNotFound(com.inventry.exception.UserNotFoundException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
}
