package com.inventry.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_history")
@Getter
@Setter
public class ProductHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Product basic details ---
    @Column(name = "product_id")
    private Long productId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 60)
    private String sku;

    @Column(length = 500)
    private String description;

    private Double price;

    private Integer stock;

    @Column(length = 30)
    private String unit;

    private Boolean active;

    // --- Relations ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    // ✅ Supplier reference (one column only)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_ids")
    private Supplier supplier;

    // --- Audit info ---
    @Column(length = 20)
    private String action;

    @Column(name = "modified_by", length = 100)
    private String modifiedBy;

    @Column(name = "modified_date")
    private LocalDateTime modifiedDate;
}

