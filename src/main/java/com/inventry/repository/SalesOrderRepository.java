package com.inventry.repository;

import com.inventry.model.OrderStatus;
import com.inventry.model.SalesOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    // Existing filter method (List)
    @Query("SELECT s FROM SalesOrder s " +
            "WHERE (:customerId IS NULL OR s.customer.id = :customerId) " +
            "AND (:from IS NULL OR s.createdAt >= :from) " +
            "AND (:to IS NULL OR s.createdAt <= :to) " +
            "AND (:status IS NULL OR s.status = :status)")
    List<SalesOrder> findByFilters(@Param("customerId") Long customerId,
                                   @Param("from") LocalDateTime from,
                                   @Param("to") LocalDateTime to,
                                   @Param("status") OrderStatus status);

    // New: Pagination version
    @Query("SELECT s FROM SalesOrder s " +
            "WHERE (:customerId IS NULL OR s.customer.id = :customerId) " +
            "AND (:from IS NULL OR s.createdAt >= :from) " +
            "AND (:to IS NULL OR s.createdAt <= :to) " +
            "AND (:status IS NULL OR s.status = :status)")
    Page<SalesOrder> findByFilters(@Param("customerId") Long customerId,
                                   @Param("from") LocalDateTime from,
                                   @Param("to") LocalDateTime to,
                                   @Param("status") OrderStatus status,
                                   Pageable pageable);

    @Query("SELECT MAX(s.id) FROM SalesOrder s")
    Long findMaxId();
}
