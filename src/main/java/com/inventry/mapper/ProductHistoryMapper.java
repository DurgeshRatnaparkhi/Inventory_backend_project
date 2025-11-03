package com.inventry.mapper;

import com.inventry.dto.ProductHistoryDto;
import com.inventry.model.ProductHistory;

public class ProductHistoryMapper {

    // ---------- Entity → DTO ----------
    public static ProductHistoryDto toDto(ProductHistory history) {
        if (history == null) return null;

        return ProductHistoryDto.builder()
                .id(history.getId())
                .productId(history.getProductId())
                .name(history.getName())
                .sku(history.getSku())
                .description(history.getDescription())
                .price(history.getPrice())
                .stock(history.getStock())
                .unit(history.getUnit())
                .active(history.getActive())

                // ✅ Category
                .categoryId(history.getCategory() != null ? history.getCategory().getId() : null)
                .categoryName(history.getCategory() != null ? history.getCategory().getName() : null)

                // ✅ Warehouse
                .warehouseId(history.getWarehouse() != null ? history.getWarehouse().getId() : null)
                .warehouseName(history.getWarehouse() != null ? history.getWarehouse().getName() : null)

                // ✅ Supplier (single)
                .supplierId(history.getSupplier() != null ? history.getSupplier().getId() : null)
                .supplierName(history.getSupplier() != null ? history.getSupplier().getName() : null)

                .action(history.getAction())
                .modifiedBy(history.getModifiedBy())
                .modifiedDate(history.getModifiedDate())
                .build();
    }

    // ---------- DTO → Entity ----------
    public static ProductHistory toEntity(ProductHistoryDto dto) {
        if (dto == null) return null;

        ProductHistory history = new ProductHistory();
        history.setId(dto.getId());
        history.setProductId(dto.getProductId());
        history.setName(dto.getName());
        history.setSku(dto.getSku());
        history.setDescription(dto.getDescription());
        history.setPrice(dto.getPrice());
        history.setStock(dto.getStock());
        history.setUnit(dto.getUnit());
        history.setActive(dto.getActive());

        // Category / Warehouse / Supplier are usually set in the service layer
        // after fetching them by ID from their respective repositories.

        history.setAction(dto.getAction());
        history.setModifiedBy(dto.getModifiedBy());
        history.setModifiedDate(dto.getModifiedDate());
        return history;
    }
}

