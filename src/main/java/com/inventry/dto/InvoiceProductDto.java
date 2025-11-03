package com.inventry.dto;

import lombok.Data;

@Data
public class InvoiceProductDto {
    private Long productId;
    private String productName;
    private Integer quantity;
    private Double unitPrice;
    private Double totalAmount;
}
