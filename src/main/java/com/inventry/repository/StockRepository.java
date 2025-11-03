package com.inventry.repository;

import com.inventry.model.Stock;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * StockRepository provides CRUD and custom operations for the Stock entity.
 *
 * Extends JpaRepository to automatically get standard methods like:
 * - save() → create or update a stock record
 * - findById() → fetch a stock by its ID
 * - findAll() → retrieve all stock records
 * - deleteById() → remove a stock record by ID
 *
 * Custom query methods include:
 * - findByWarehouseIdWithProductAndWarehouse(Long warehouseId):
 *   Fetches stock records for a specific warehouse along with associated product and warehouse details.
 *
 * - findByProductIdAndWarehouseId(Long productId, Long warehouseId):
 *   Finds a stock entry for a specific product in a specific warehouse.
 *
 * - findByProductId(Long productId):
 *   Lists all stock records for a given product across all warehouses.
 *
 * - updateStock(Long stockId, Integer quantity):
 *   Updates the quantity of a stock record. Marked with @Modifying and @Transactional to allow write operation.
 *
 * - sumQuantityByProductId(Long productId):
 *   Calculates the total quantity of a product across all warehouses.
 */
@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    @Query("SELECT s FROM Stock s JOIN FETCH s.product JOIN FETCH s.warehouse WHERE s.warehouse.id = :warehouseId")
    List<Stock> findByWarehouseIdWithProductAndWarehouse(@Param("warehouseId") Long warehouseId);

    Optional<Stock> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    List<Stock> findByProductId(Long productId);

    @Modifying
    @Transactional
    @Query("UPDATE Stock s SET s.quantity = :quantity WHERE s.id = :stockId")
    void updateStock(@Param("stockId") Long stockId, @Param("quantity") Integer quantity);

    @Query("SELECT COALESCE(SUM(s.quantity), 0) FROM Stock s WHERE s.product.id = :productId")
    int sumQuantityByProductId(@Param("productId") Long productId);
}
