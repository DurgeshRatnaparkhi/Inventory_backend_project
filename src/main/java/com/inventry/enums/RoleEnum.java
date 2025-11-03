package com.inventry.enums;

/** Enum representing all user roles in the inventory system */
public enum RoleEnum {
    ROLE_ADMIN,    // Admin with full system access
    ROLE_MANAGER,  // Manager with product/warehouse management rights
    ROLE_SALES,    // Sales user with order and product viewing rights
    ROLE_AUDITOR,  // Auditor for monitoring and reporting
   ROLE_CUSTOMER, // Customer with limited access (ordering/viewing)
    ROLE_USER      // Generic user role
}
