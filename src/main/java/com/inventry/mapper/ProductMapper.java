package com.inventry.mapper;

import com.inventry.dto.ProductDto;
import com.inventry.model.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ProductMapper {

    // Convert Product entity -> ProductDto
    public static ProductDto toDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .unit(product.getUnit())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .warehouseId(product.getWarehouse() != null ? product.getWarehouse().getId() : null)
                .stockIds(product.getStocks() != null
                        ? product.getStocks().stream().map(Stock::getId).toList()
                        : List.of())
                .supplierIds(product.getSuppliers() != null
                        ? product.getSuppliers().stream().map(Supplier::getId).collect(Collectors.toSet())
                        : Set.of())
                .supplierNames(product.getSuppliers() != null
                        ? product.getSuppliers().stream().map(Supplier::getName).collect(Collectors.toSet())
                        : Set.of())
                .build();
    }

    // ✅ Simple version for creation/update (no relations)
    public static Product toEntity(ProductDto dto) {
        Product product = new Product();
        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setSku(dto.getSku());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setUnit(dto.getUnit());
        return product;
    }

    // Advanced version if all objects are already fetched
    public static Product toEntity(ProductDto dto, Category category, List<Stock> stocks, Set<Supplier> suppliers, Warehouse warehouse) {
        Product product = new Product();
        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setSku(dto.getSku());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setUnit(dto.getUnit());
        product.setCategory(category);
        product.setStocks(stocks);
        product.setSuppliers(suppliers);
        product.setWarehouse(warehouse);
        return product;
    }
}
