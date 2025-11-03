package com.inventry.service.serviceimpl;

import com.inventry.model.PurchaseInvoice;
import com.inventry.model.User;
import com.inventry.repository.PurchaseInvoiceRepository;
import com.inventry.repository.UserRepository;
import com.inventry.service.PurchaseInvoiceService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseInvoiceServiceImpl implements PurchaseInvoiceService {

    private final PurchaseInvoiceRepository repository;
    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public PurchaseInvoice createInvoice(PurchaseInvoice invoice) {
        // Attempt to interpret supplierName as an ID and replace it with the supplier's actual name
        try {
            Long supplierId = Long.parseLong(invoice.getSupplierName());
            String supplierName = entityManager.createQuery(
                            "SELECT s.name FROM Supplier s WHERE s.id = :id", String.class)
                    .setParameter("id", supplierId)
                    .getSingleResult();
            invoice.setSupplierName(supplierName); // Replace numeric supplier ID with actual name
        } catch (NumberFormatException ignored) {
            // If supplierName is already a name, skip conversion
        }

        // Retrieve details of the currently authenticated admin user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername(); // Typically the email address

            // Fetch full User entity to extract name and email
            User adminUser = userRepository.findByEmail(username)
                    .orElseThrow(() -> new EntityNotFoundException("Admin user not found"));

            invoice.setSentTo(adminUser.getName());       // Assign admin's full name
            invoice.setAdminEmail(adminUser.getEmail());  // Assign admin's email address
        }

        // Calculate financial totals for the invoice
        double subtotal = invoice.getItems().stream().mapToDouble(i -> i.getTotal()).sum(); // Sum of all item totals
        double tax = subtotal * 0.12; // Apply 12% tax
        invoice.setSubtotal(subtotal);
        invoice.setTax(tax);
        invoice.setGrandTotal(subtotal + tax); // Compute grand total including tax

        // Save and return the newly created invoice record
        return repository.save(invoice);
    }

    @Override
    public Page<PurchaseInvoice> getAllInvoices(int page, int size, String search) {
        // Force sort: latest purchase first (by id descending)
        Pageable sortedPageable = PageRequest.of(
                page,
                size,
                Sort.by("id").descending()
        );

        if (search == null || search.isBlank()) {
            return repository.findAll(sortedPageable);
        } else {
            return repository.searchInvoices(search, sortedPageable);
        }
    }

    @Override
    public PurchaseInvoice getInvoiceById(Long id) {
        // Retrieve a specific invoice by its ID, or throw an exception if not found
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("PurchaseInvoice not found with id: " + id));
    }
}
