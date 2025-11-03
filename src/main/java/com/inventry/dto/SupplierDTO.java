package com.inventry.dto;
import lombok.*;
        import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierDTO {
    private Long id;           // Supplier ID
    private String name;       // Supplier Name
    private String contact;    // Contact Person
    private String email;      // Email Address
    private String phone;      // Phone Number

}
