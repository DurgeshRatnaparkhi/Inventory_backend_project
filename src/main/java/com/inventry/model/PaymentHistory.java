package com.inventry.model;

import com.inventry.enums.PaymentMode;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String paymentId;   // Razorpay payment_id or internal cash ref
    private String orderId;// Razorpay order_id if applicable
    @Column(name = "invoice_id", nullable = true)
    private Long invoiceId;
    private String invoiceNo;
    private String customerName;
    private String customerEmail;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private PaymentMode paymentMode; // ONLINE / CASH

    private String status;  // SUCCESS / FAILED
    private String remarks;

    private Instant createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = Instant.now();
    }
}
