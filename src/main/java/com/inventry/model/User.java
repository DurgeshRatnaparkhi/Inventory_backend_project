package com.inventry.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    @Email
    @Column(unique = true)
    private String email;

    @NotBlank
    @Column(unique = true)
    private String username;

    @NotBlank
    private String password;

    private String otp;

    // ✅ Initialize roles to avoid null
    @ManyToMany(fetch = FetchType.EAGER)
    private Set<Role> roles = new HashSet<>();

    private LocalDateTime otpExpiry;

    public User(String name, String email, String username, Set<Role> roles) {
        this.name = name;
        this.email = email;
        this.username = username;
        this.roles = (roles != null) ? roles : new HashSet<>(); // ✅ safe init
    }
    // 🆕 Relationship with warehouses
    @OneToMany(mappedBy = "manager")
    @JsonManagedReference
    private List<Warehouse> warehouses;
}
