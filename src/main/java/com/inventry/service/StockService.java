package com.inventry.service;

import com.inventry.dto.StockRequest;
import com.inventry.dto.StockResponse;
import com.inventry.model.Product;

import java.util.List;

public interface StockService {

    // ========================= GET STOCK =========================
    // Retrieves all stock items for a specific warehouse
    List<StockResponse> getStockByWarehouse(Long warehouseId);

    // ========================= GET PRODUCTS =========================
    // Retrieves all products in the system
    List<Product> getAllProducts();

    // ========================= CREATE STOCK =========================
    // Creates a stock entry for a given product in a specific warehouse
    StockResponse createStock(Long productId, Long warehouseId, Integer quantity);

    // ========================= UPDATE STOCK =========================
    // Updates an existing stock entry with new quantity or product/warehouse
    StockResponse updateStock(Long stockId, StockRequest request);

    // ========================= DELETE STOCK =========================
    // Deletes a stock entry and updates the total product stock accordingly
    void deleteStock(Long stockId);
}
