package com.inventry.service;

import com.inventry.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CustomerService {

    // Create a new customer and return the saved entity
    Customer createCustomer(Customer customer);

    // Update an existing customer by ID and return the updated entity
    Customer updateCustomer(Long id, Customer customer);

    // Delete a customer by ID
    void deleteCustomer(Long id);

    // Retrieve a customer by ID (optional if not found)
    Optional<Customer> getCustomerById(Long id);

    // Retrieve all customers as a list
    List<Customer> getAllCustomers();

    // Retrieve all customers with pagination support
    Page<Customer> getAllCustomers(Pageable pageable);
}
