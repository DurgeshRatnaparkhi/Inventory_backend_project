package com.inventry.dto;

import com.inventry.enums.PaymentStatus;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentHistoryDTO {
    private Long id;

    // pass salesInvoiceId in request body
    private Long salesInvoiceId;

    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String paymentMethod;

    // amount will be populated from SalesInvoice.grandTotal (do not send from client)
    private Double amount;
    private String currency;
    private PaymentStatus paymentStatus;
    private LocalDateTime paymentDate;
    private String remarks;
}

