package com.inventry.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "supplier_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long supplierId;

    private String action;   // CREATED / UPDATED / DELETED

    @Lob
    private String oldData;  // JSON of old supplier

    @Lob
    private String newData;  // JSON of new supplier

    private String changedBy;   // user name

    @Column(nullable = false)
    private LocalDateTime changedAt;
}
