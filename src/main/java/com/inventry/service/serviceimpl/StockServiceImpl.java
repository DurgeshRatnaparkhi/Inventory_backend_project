package com.inventry.service.serviceimpl;

import com.inventry.dto.StockRequest;
import com.inventry.dto.StockResponse;
import com.inventry.exception.BadRequestException;
import com.inventry.model.Product;
import com.inventry.model.Stock;
import com.inventry.model.Warehouse;
import com.inventry.repository.ProductRepository;
import com.inventry.repository.StockRepository;
import com.inventry.repository.WarehouseRepository;
import com.inventry.service.StockService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    /**
     * Retrieves all stock entries for a given warehouse along with related product and warehouse details.
     *
     * @param warehouseId ID of the warehouse
     * @return List of stock responses containing detailed product and warehouse information
     */
    @Override
    public List<StockResponse> getStockByWarehouse(Long warehouseId) {
        List<Stock> stocks = stockRepository.findByWarehouseIdWithProductAndWarehouse(warehouseId);

        return stocks.stream()
                .map(stock -> new StockResponse(
                        stock.getId(),
                        stock.getProduct().getId(),
                        stock.getProduct().getName(),
                        stock.getProduct().getSku(),
                        stock.getProduct().getPrice(),
                        stock.getProduct().getDescription(),
                        stock.getWarehouse().getId(),
                        stock.getWarehouse().getName(),
                        stock.getQuantity(),
                        stock.getProduct().getStock(),
                        stock.getCreatedBy(),
                        stock.getCreatedAt() != null ? stock.getCreatedAt().toString() : null,
                        stock.getUpdatedBy(),
                        stock.getUpdatedAt() != null ? stock.getUpdatedAt().toString() : null
                ))
                .toList();
    }

    /**
     * Retrieves all products available in the system.
     *
     * @return List of all products
     */
    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Creates or updates stock for a given product and warehouse.
     * If stock already exists for the combination, it updates the quantity.
     *
     * @param productId   ID of the product
     * @param warehouseId ID of the warehouse
     * @param quantity    Quantity to be set for the stock
     * @return StockResponse object containing saved stock details
     */
    @Override
    public StockResponse createStock(Long productId, Long warehouseId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Warehouse not found: " + warehouseId));

        // Check if stock already exists for this product and warehouse
        Stock stock = stockRepository.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElse(new Stock());

        stock.setProduct(product);
        stock.setWarehouse(warehouse);
        stock.setQuantity(quantity);

        Stock saved = stockRepository.save(stock);

        // Update total stock value in the product table
        updateProductTotalStock(product);

        return mapToResponse(saved);
    }

    /**
     * Updates an existing stock record with new product, warehouse, and quantity details.
     * Uses transactional boundary to ensure atomic operation.
     *
     * @param stockId ID of the stock to update
     * @param request Request object containing updated stock details
     * @return Updated StockResponse object
     */
    @Override
    @Transactional
    public StockResponse updateStock(Long stockId, StockRequest request) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new BadRequestException("Stock not found with id: " + stockId));

        if (request.quantity() == null || request.quantity() < 0) {
            throw new BadRequestException("Quantity must be non-negative");
        }

        // ✅ Update stock quantity
        stock.setQuantity(request.quantity());
        stockRepository.save(stock);

        // ✅ Get related product and recalculate total stock across all warehouses
        Product product = stock.getProduct();
        int totalStock = stockRepository.findByProductId(product.getId())
                .stream()
                .mapToInt(Stock::getQuantity)
                .sum();

        // ✅ Update product's total stock and save
        product.setStock(totalStock);
        productRepository.save(product);

        // ✅ Return a consistent DTO (using your existing mapper method)
        return mapToResponse(stock);
    }



    /**
     * Deletes a stock record and updates the product’s total stock.
     * If a product no longer has any stock after deletion, the product is also removed.
     *
     * @param stockId ID of the stock to delete
     */
    @Override
    public void deleteStock(Long stockId) {
        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() -> new BadRequestException("Stock not found with id: " + stockId));

        Product product = stock.getProduct();

        stockRepository.delete(stock);

        // ✅ After deletion, recalc total stock
        int totalStock = stockRepository.findByProductId(product.getId())
                .stream()
                .mapToInt(Stock::getQuantity)
                .sum();

        product.setStock(totalStock);
        productRepository.save(product);
    }


    // -------------------------------------------------------------------
    // Helper Methods
    // -------------------------------------------------------------------

    /**
     * Updates the total stock quantity for a product based on all its warehouse stock entries.
     *
     * @param product Product entity to update total stock for
     */
    private void updateProductTotalStock(Product product) {
        int totalStock = stockRepository.findByProductId(product.getId())
                .stream()
                .mapToInt(Stock::getQuantity)
                .sum();
        product.setStock(totalStock);
        productRepository.save(product);
    }

    /**
     * Converts a Stock entity into a StockResponse DTO.
     *
     * @param stock Stock entity
     * @return StockResponse DTO containing mapped values
     */
    private StockResponse mapToResponse(Stock stock) {
        Product product = stock.getProduct();
        Warehouse warehouse = stock.getWarehouse();
        return new StockResponse(
                stock.getId(),
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getPrice(),
                product.getDescription(),
                warehouse.getId(),
                warehouse.getName(),
                stock.getQuantity(),
                product.getStock(),
                stock.getCreatedBy(),
                stock.getCreatedAt() != null ? stock.getCreatedAt().toString() : null,
                stock.getUpdatedBy(),
                stock.getUpdatedAt() != null ? stock.getUpdatedAt().toString() : null
        );
    }
}