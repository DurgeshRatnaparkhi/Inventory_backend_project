package com.inventry.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreateSalesOrderRequest {
    private Long customerId;   // user id (who is customer)

    // ✅ New field: list of products in the order
    private List<ProductOrderDto> products;

    // Nested DTO for each product in the order
    @Data
    public static class ProductOrderDto {
        private Long productId;
        private Long warehouseId;
        private Integer quantity;
    }
}
