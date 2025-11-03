package com.inventry.service;

import com.inventry.dto.ProductDto;
import com.inventry.dto.ProductHistoryDto;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;

public interface ProductService {

    // ➕ Add product
    ProductDto addProduct(ProductDto dto);

    // 📋 Get all products (basic) with pagination, oldest entries first
    Page<ProductDto> getAllProducts(Long categoryId, String name, String sku, int page, int size);

    // ✏️ Update product
    ProductDto updateProduct(Long id, ProductDto dto);

    // ❌ Delete product
    void deleteProduct(Long id);

    // 🔍 Get product by ID
    ProductDto getProductById(Long id);

    // 🔍 Search products with keyword + optional date range, oldest entries first
    Page<ProductDto> searchProducts(String query, int page, int size, LocalDateTime fromDate, LocalDateTime toDate);

    // 📅 Get all products with filters + date range + sorting, oldest entries first
    Page<ProductDto> getAllProducts(
            Long categoryId,
            String search,
            String sortBy,
            int page,
            int size,
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    // 📜 Get full product history (paginated, oldest entries first)
    Page<ProductHistoryDto> getAllProductHistory(int page, int size);

    List<ProductDto> getProductsBySupplierId(Long supplierId);

}
