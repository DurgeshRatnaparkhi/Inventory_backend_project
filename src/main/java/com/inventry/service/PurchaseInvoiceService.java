package com.inventry.service;

import com.inventry.model.PurchaseInvoice;
import org.springframework.data.domain.Page;

import java.util.List;

public interface PurchaseInvoiceService {

    // Create a new purchase invoice
    PurchaseInvoice createInvoice(PurchaseInvoice invoice);

    // Retrieve all purchase invoices
    Page<PurchaseInvoice> getAllInvoices(int page, int size, String search);

    // Retrieve a purchase invoice by its ID
    PurchaseInvoice getInvoiceById(Long id);
}
