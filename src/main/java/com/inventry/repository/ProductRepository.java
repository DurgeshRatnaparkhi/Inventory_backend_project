package com.inventry.repository;

import com.inventry.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE p.name = :name AND p.sku = :sku AND p.price = :price AND p.category.id = :categoryId")
    Optional<Product> findByNameSkuPriceAndCategory(
            @Param("name") String name,
            @Param("sku") String sku,
            @Param("price") Double price,
            @Param("categoryId") Long categoryId
    );

    // Enhanced search across Product, Category, Supplier, and Warehouse
    @Query("SELECT DISTINCT p FROM Product p " +
            "LEFT JOIN p.category c " +
            "LEFT JOIN p.suppliers s " +
            "LEFT JOIN p.warehouse w " +
            "WHERE (LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(s.email) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(s.phone) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(w.name) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND p.active = true")
    Page<Product> searchByKeyword(@Param("query") String query, Pageable pageable);

    // Filter products by category
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    // Filter by supplier
    @Query("SELECT p FROM Product p JOIN p.suppliers s WHERE s.id = :supplierId")
    Page<Product> findBySupplierId(@Param("supplierId") Long supplierId, Pageable pageable);

    // Filter by warehouse
    @Query("SELECT p FROM Product p WHERE p.warehouse.id = :warehouseId")
    Page<Product> findByWarehouseId(@Param("warehouseId") Long warehouseId, Pageable pageable);

    // Search only by product name
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // SKU check
    boolean existsBySku(String sku);

    // New date filters
    // Date range only
    Page<Product> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    // Keyword + date

    @Query("SELECT p FROM Product p " +
            "LEFT JOIN p.suppliers s " +
            "LEFT JOIN p.warehouse w " +
            "WHERE p.createdAt BETWEEN :start AND :end " +
            "AND (" +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(w.name) LIKE LOWER(CONCAT('%', :keyword, '%'))" +
            ")")
    Page<Product> findByCreatedAtBetweenAndKeyword(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    List<Product> findBySuppliers_Id(Long supplierId);


//    // New: Search + Date filter
//    Page<Product> findByCreatedAtBetweenAndNameContainingIgnoreCase(
//            LocalDateTime start,
//            LocalDateTime end,
//            String name,
//            Pageable pageable
//    );
}
