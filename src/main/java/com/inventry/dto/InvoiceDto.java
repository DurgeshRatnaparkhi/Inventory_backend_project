package com.inventry.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InvoiceDto {
    private Long id;
    private String invoiceNo;
    private Long orderId;
    private String orderNo;
    private String customerName;
    private String customerEmail;
    private Double subtotal;
    private Double tax;
    private Double grandTotal;
    private String paymentStatus;
    private LocalDateTime createdAt;

    private List<InvoiceProductDto> products;
}
