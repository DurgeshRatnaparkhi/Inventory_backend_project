package com.inventry.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SalesOrderResponseDto {
    private Long id;               // order id
    private String orderNo;
    private Long customerId; // order number
    private String customerName;   // customer name
    private String status;         // order status
    private LocalDateTime createdAt;
    private List<SalesOrderItemDto> items; // list of products in this order


    private Double price;



    private Double totalAmount;

    public SalesOrderResponseDto() {
    }
}

