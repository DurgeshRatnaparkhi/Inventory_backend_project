package com.inventry.controller;

import com.inventry.dto.StockRequest;
import com.inventry.dto.StockResponse;
import com.inventry.model.Product;
import com.inventry.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;

import java.util.List;

/**
 * StockController handles all stock-related operations such as
 * adding, updating, deleting stock entries, and retrieving stock data.
 * This acts as the REST API layer between frontend requests and the service layer.
 */
@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
@Tag(name = "Stock Management", description = "APIs for managing stock, products, and warehouse inventory levels (Admin & Manager)")
public class StockController {

    // Injecting StockService using Lombok's @RequiredArgsConstructor
    // The service layer contains the core business logic for stock operations
    private final StockService stockService;

    /**
     * Fetches all stock entries (products) associated with a specific warehouse.
     * @param id - ID of the warehouse
     * @return List of StockResponse objects for the given warehouse
     */
    @Operation(
            summary = "Get products by warehouse ID",
            description = "Retrieve all stock entries (products) that belong to a specific warehouse, identified by its warehouse ID."
    )

    @GetMapping("/warehouse/{id}/products")
    public ResponseEntity<List<StockResponse>> getProductsByWarehouse(
            @Parameter(description = "Warehouse ID to fetch products for", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(stockService.getStockByWarehouse(id));
    }

    /**
     * Adds a new stock entry for a product in a specific warehouse.
     * The quantity parameter defines how many items are being added.
     * @param productId - ID of the product
     * @param warehouseId - ID of the warehouse
     * @param quantity - quantity to be added
     * @return Created StockResponse object containing updated stock info
     */
    @Operation(
            summary = "Add new stock entry",
            description = "Create a new stock record for a given product in a specific warehouse with the specified quantity."
    )

    @PostMapping("/add")
    public ResponseEntity<StockResponse> addStock(
            @Parameter(description = "Product ID to add stock for", required = true)
            @RequestParam Long productId,
            @Parameter(description = "Warehouse ID where stock will be added", required = true)
            @RequestParam Long warehouseId,
            @Parameter(description = "Quantity to be added", required = true)
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(stockService.createStock(productId, warehouseId, quantity));
    }

    /**
     * Retrieves all available products from the system.
     * This helps when choosing a product to manage stock.
     * @return List of all products
     */
    @Operation(
            summary = "Get all available products",
            description = "Fetch a list of all products available in the system. Useful for selecting products to manage stock."
    )

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(stockService.getAllProducts());
    }

    /**
     * Updates the stock details for a specific stock ID.
     * Only ADMIN and MANAGER roles are authorized to perform this action.
     * @param id - Stock ID that needs to be updated
     * @param request - Contains new stock details (like quantity, warehouse, etc.)
     * @return Updated StockResponse with new stock information
     */
    @Operation(
            summary = "Update existing stock",
            description = "Update stock details such as quantity, warehouse, or product information for a specific stock record."
    )

    @PutMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<StockResponse> updateStock(
            @Parameter(description = "Stock ID to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "Updated stock details object", required = true)
            @RequestBody StockRequest request) {
        return ResponseEntity.ok(stockService.updateStock(id, request));
    }

    /**
     * Deletes a specific stock entry by ID.
     * Also ensures that related product stock counts are updated accordingly in the service layer.
     * @param id - ID of the stock entry to be deleted
     * @return Empty 200 OK response upon successful deletion
     */
    @Operation(
            summary = "Delete stock by ID",
            description = "Remove a stock record from the system by its stock ID. This also updates related product stock counts."
    )

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteStock(
            @Parameter(description = "Stock ID to delete", required = true)
            @PathVariable Long id) {
        stockService.deleteStock(id);  // Delegates deletion logic to the service layer
        return ResponseEntity.ok().build(); // Returns 200 OK with no content
    }

}
