package com.inventry.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class AuditLogDTO {
    private Long id;
    private String entityName;
    private String action;
    private String username;       // instead of userId
    private String productName;    // instead of productId
    private Integer quantity;
    private String warehouseName;  // instead of warehouseId
    private LocalDateTime timestamp;
}
