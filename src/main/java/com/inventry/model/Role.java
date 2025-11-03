package com.inventry.model;

import com.inventry.enums.RoleEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('ROLE_ADMIN','ROLE_USER','ROLE_MANAGER','ROLE_SALES','ROLE_AUDITOR','ROLE_CUSTOMER')")
    private RoleEnum name;

}
