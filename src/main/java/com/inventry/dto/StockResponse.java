package com.inventry.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockResponse {
    private Long id;
    private Long productId;
    private String productName;
    private String sku;
    private Double price;
    private String description;
    private Long warehouseId;
    private String warehouseName;
    private Integer warehouseQuantity; // quantity in this warehouse
    private Integer availableStock;    // total product stock
    private String createdBy;
    private String createdAt;
    private String updatedBy;
    private String updatedAt;
}
