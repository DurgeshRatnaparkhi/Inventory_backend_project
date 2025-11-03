package com.inventry.dto;

//  Immutable DTO for creating or updating stock entries via API requests
public record StockRequest(
        Long productId,   //  ID of the product to add/update in stock
        Long warehouseId, //  ID of the warehouse where the stock is stored
        Integer quantity  //  Quantity of the product to add/update
) { }
