package com.inventry.repository;

import com.inventry.model.PurchaseInvoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * PurchaseInvoiceRepository provides CRUD operations for the PurchaseInvoice entity.
 *
 *  Extends JpaRepository to leverage built-in JPA methods such as:
 *    - save() → to create or update a purchase invoice
 *    - findById() → to fetch a purchase invoice by its ID
 *    - findAll() → to retrieve all purchase invoices
 *    - deleteById() → to delete a purchase invoice by ID
 *
 * Spring Data JPA automatically generates the implementation at runtime, so no manual implementation is required.
 * Custom query methods can be added here if needed in the future.
 */
@Repository
public interface PurchaseInvoiceRepository extends JpaRepository<PurchaseInvoice, Long> {
    @Query("SELECT p FROM PurchaseInvoice p " +
            "WHERE LOWER(p.invoiceNo) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "   OR LOWER(p.supplierName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<PurchaseInvoice> searchInvoices(@Param("search") String search, Pageable pageable);
}