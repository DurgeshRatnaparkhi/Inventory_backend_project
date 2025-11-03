package com.inventry.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseInvoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNo;
    private String supplierName;


    private String supplierContact;

    private String sentTo; // usually "Admin"
    private String adminEmail;

    private LocalDate date;

    private Double subtotal;
    private Double tax;
    private Double grandTotal;

    private String paymentStatus; // PAID / UNPAID

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "purchase_invoice_id")
    private List<InvoiceItem> items;

    private LocalDate createdAt = LocalDate.now();
    private LocalDate updatedAt = LocalDate.now();
}
