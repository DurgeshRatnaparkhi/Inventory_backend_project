package com.inventry.dto;

import lombok.Data;

@Data               /** Lombok annotation to generate getters, setters, toString, equals, and hashCode */
public class LoginRequest
{

    private String username;   /**  Username or email provided by the user for login */
    private String password;   /**  Password provided by the user for authentication */
}
