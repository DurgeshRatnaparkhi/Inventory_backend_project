package com.inventry.model;
import jakarta.persistence.*;
        import lombok.*;
        import java.util.Set;
@Entity
@Table(name = "supplier")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;        // Primary Key
    private String name;    // Supplier Name
    private String contact; // Contact Person
    @Column(unique = true)  // UNIQUE constraint added
    private String email;   // Email Address
    private String phone;   // Phone Number

}
