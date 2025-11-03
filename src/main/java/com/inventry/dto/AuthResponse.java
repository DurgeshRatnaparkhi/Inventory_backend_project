package com.inventry.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
@AllArgsConstructor //  Lombok annotation to generate an all-args constructor
public class AuthResponse {

    private String token;  //  JWT or session token for authentication
    private Long userId;   //  Unique ID of the authenticated user
    private String role;   //  Role of the user (e.g., ADMIN, CUSTOMER)
    private String name;   //  Name of the authenticated user
    private String gmail;  //  Email of the authenticated user

    // Constructor without token (useful before login or when token is not generated yet)
    public AuthResponse(Long userId, String role, String name, String gmail) {
        this.userId = userId;
        this.role = role;
        this.name = name;
        this.gmail = gmail;
    }
}
