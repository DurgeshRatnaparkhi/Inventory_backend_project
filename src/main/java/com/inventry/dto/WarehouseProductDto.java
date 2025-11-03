package com.inventry.dto;

public record WarehouseProductDto(
        Long productId,
        String productName,
        String sku,
        Double price,
        Integer warehouseQuantity
) {}
