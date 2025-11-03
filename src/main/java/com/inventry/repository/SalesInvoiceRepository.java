package com.inventry.repository;

import com.inventry.model.SalesInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * SalesInvoiceRepository provides CRUD operations for the SalesInvoice entity.
 *
 * Extends JpaRepository to automatically gain common database operations such as:
 *    - save() → to create or update a sales invoice
 *    - findById() → to fetch a sales invoice by its ID
 *    - findAll() → to retrieve all sales invoices
 *    - deleteById() → to remove a sales invoice by ID
 *
 * Custom Query Method:
 *    - findBySalesOrderId(Long orderId): Retrieves a sales invoice linked to a specific sales order.
 *      Returns an Optional to safely handle cases where no invoice exists for the given order.
 *
 * Spring Data JPA automatically generates the implementation at runtime.
 */
public interface SalesInvoiceRepository extends JpaRepository<SalesInvoice, Long> {
    Optional<SalesInvoice> findBySalesOrderId(Long orderId);
}
