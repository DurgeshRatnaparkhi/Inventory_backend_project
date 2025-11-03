package com.inventry.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductHistoryDto {

    private Long id;
    private Long productId;
    private String name;
    private String sku;
    private String description;
    private Double price;
    private Integer stock;
    private String unit;
    private Boolean active;

    // 🔹 Category info
    private Long categoryId;
    private String categoryName;

    // 🔹 Warehouse info
    private Long warehouseId;
    private String warehouseName;

    // 🔹 Supplier info (single)
    private Long supplierId;
    private String supplierName;

    // 🔹 Audit info
    private String action;       // INSERT / UPDATE / DELETE
    private String modifiedBy;
    private LocalDateTime modifiedDate;
}

