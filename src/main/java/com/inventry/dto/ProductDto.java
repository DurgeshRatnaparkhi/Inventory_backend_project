package com.inventry.dto;

import lombok.*;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {
    private Long id;
    private String name;
    private String sku;
    private String description;
    private Double price;
    private Integer stock; // total stock across warehouses
    private String unit;
    //private Set<Long> supplierIds;       // IDs for saving/updating
    private Set<String> supplierNames;   // Names for frontend display


    private Long categoryId;
    private List<Long> stockIds; // optional, for existing stocks
    private Set<Long> supplierIds; // suppliers
    private Long warehouseId; // warehouse for automatic stock creation
}
