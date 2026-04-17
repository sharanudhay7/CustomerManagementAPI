package com.customerapi.controller;

import com.customerapi.dto.CustomerResponseDTO;
import com.customerapi.entity.Customer;
import com.customerapi.service.CustomerService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/customers")
@Validated
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService service;




    @PostMapping
    public Customer createCustomer(@Valid @RequestBody Customer customer) {
        logger.debug("Received request to create customer: {}", customer.getId());
        Customer createdCustomer = service.create(customer);
        logger.debug("Customer created successfully with ID: {}", createdCustomer.getId());
        return createdCustomer;
    }

    @GetMapping("/{id}")
    public CustomerResponseDTO getById(@PathVariable UUID id) {
        logger.debug("Received request to fetch customer with ID(getById): {}", id);
        CustomerResponseDTO response = service.get(id);
        logger.debug("Customer fetched successfully with ID: {}", id);
        return response;
    }

    @GetMapping("/search/by-name")
    public List<CustomerResponseDTO> getByName(@RequestParam String name) {
        logger.debug("Received request to search customers by name: {}", name);
        List<CustomerResponseDTO> response = service.getByName(name);
        logger.debug("Found {} customers for name: {}", response.size(), name);
        return response;
    }

    @GetMapping("/search/by-email")
    public CustomerResponseDTO getByEmail(@RequestParam String email) {
        logger.debug("Received request to fetch customer with email: {}", email);
        CustomerResponseDTO response = service.getByEmail(email);
        logger.debug("Customer fetched successfully with email: {}", email);
        return response;
    }

    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable UUID id,
                                   @Valid @RequestBody Customer customer) {
        logger.debug("Received request to update customer with ID: {}", id);
        Customer updatedCustomer = service.update(id, customer);
        logger.debug("Customer updated successfully with ID: {}", id);
        return updatedCustomer;
    }

    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable UUID id) {
        logger.debug("Received request to delete customer with ID: {}", id);
        service.delete(id);
        logger.debug("Customer deleted successfully with ID: {}", id);
    }
}