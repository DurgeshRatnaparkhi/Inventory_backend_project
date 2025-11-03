package com.inventry.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data                /** Lombok annotation to generate getters, setters, toString, equals, and hashCode */
@AllArgsConstructor  /** Lombok annotation to generate a constructor with all fields */
public class UserDto {

    private Long id;    /**  Unique identifier for the user */
    private String name; /**  Full name of the user */
    private String email; /**  Email address of the user (used for login/communication) */
    private String role;
    private List<Long> warehouseIds;/** Role of the user (e.g., ROLE_ADMIN, ROLE_MANAGER) *//** Role of the user (e.g., ROLE_ADMIN, ROLE_MANAGER) */
}
