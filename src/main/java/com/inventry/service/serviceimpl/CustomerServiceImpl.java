package com.inventry.service.serviceimpl;

import com.inventry.model.Customer;
import com.inventry.repository.CustomerRepository;
import com.inventry.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Log4j2
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    // ========================= CREATE CUSTOMER =========================
    @Override
    @Transactional
    public Customer createCustomer(Customer customer) {
        log.info("Creating customer with email: {}", customer.getEmail());
        if (customerRepository.existsByEmail(customer.getEmail())) {
            log.warn("Duplicate email detected: {}", customer.getEmail());
            throw new RuntimeException("Email already exists: " + customer.getEmail());
        }
        Customer saved = customerRepository.save(customer);
        log.info("Customer created successfully with id={}", saved.getId());
        return saved;
    }

    // ========================= UPDATE CUSTOMER =========================
    @Override
    @Transactional
    public Customer updateCustomer(Long id, Customer customer) {
        log.info("Updating customer id={}", id);
        return customerRepository.findById(id)
                .map(existing -> {
                    if (!existing.getEmail().equals(customer.getEmail())
                            && customerRepository.existsByEmail(customer.getEmail())) {
                        log.warn("Duplicate email detected during update: {}", customer.getEmail());
                        throw new RuntimeException("Email already exists: " + customer.getEmail());
                    }
                    existing.setName(customer.getName());
                    existing.setEmail(customer.getEmail());
                    existing.setPhone(customer.getPhone());
                    existing.setAddress(customer.getAddress());
                    Customer updated = customerRepository.save(existing);
                    log.info("Customer updated successfully id={}", updated.getId());
                    return updated;
                })
                .orElseThrow(() -> {
                    log.error("Customer not found with id={}", id);
                    return new RuntimeException("Customer not found with id " + id);
                });
    }

    // ========================= DELETE CUSTOMER =========================
    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        log.info("Deleting customer id={}", id);
        if (!customerRepository.existsById(id)) {
            log.error("Customer not found with id={}", id);
            throw new RuntimeException("Customer not found with id " + id);
        }
        customerRepository.deleteById(id);
        log.info("Customer deleted successfully id={}", id);
    }

    // ========================= GET ONE =========================
    @Override
    public Optional<Customer> getCustomerById(Long id) {
        log.debug("Fetching customer by id={}", id);
        return customerRepository.findById(id);
    }

    // ========================= GET ALL =========================
    @Override
    public List<Customer> getAllCustomers() {
        log.debug("Fetching all customers (non-paged)");
        return customerRepository.findAll();
    }

    // ========================= GET ALL with Pagination =========================
    @Override
    public Page<Customer> getAllCustomers(Pageable pageable) {
        log.debug("Fetching customers with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("id").descending() // latest first
        );
        return customerRepository.findAll(sortedPageable);
    }
}
