package com.inventry.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor    // ✅ Add this
@Builder              // ✅ Optional but useful
public class WarehouseHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long warehouseId;
    private String action;
    private String changedBy;
    private LocalDateTime changedAt;
    private String oldData;
    private String newData;
}
