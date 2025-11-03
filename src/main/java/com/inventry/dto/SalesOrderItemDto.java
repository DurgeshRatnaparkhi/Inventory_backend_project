package com.inventry.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalesOrderItemDto {
    private String productName;
    private String warehouseName;
    private int quantity;
    private int warehouseQuantity;
    private int availableStock;
    private Long productId;
    private Long warehouseId;

    private Double price;


    private Double totalAmount;



}
