package com.customerapi.service;

import com.customerapi.dto.CustomerResponseDTO;
import com.customerapi.entity.Customer;
import com.customerapi.exception.DataNotFoundException;
import com.customerapi.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository repository;

    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

    public Customer create(Customer customer) {
        logger.debug("Creating customer with email: {}", customer.getEmail());
        // ✅ Duplicate email check
        if (repository.findByEmail(customer.getEmail()).isPresent()) {
            logger.error("Email already exists to create: {}", customer.getEmail());
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
        }
        //Date check
        if (customer.getLastPurchaseDate() != null &&
                customer.getLastPurchaseDate().isAfter(LocalDate.now())) {

            logger.error("Invalid lastPurchaseDate: {} for customer ID: {}",
                    customer.getLastPurchaseDate());

            throw new ResponseStatusException( HttpStatus.BAD_REQUEST,
                    "Last purchase date cannot be in the future");
        }
        Customer savedCustomer = repository.save(customer);
        logger.debug("Customer created successfully with ID: {}", savedCustomer.getId());
        return savedCustomer;
    }

    public CustomerResponseDTO get(UUID id) {
        logger.debug("CustomerResponseDTO-begin :{}",id);
        Customer c = repository.findById(id)
           .orElseThrow(() -> {
                logger.error("Customer not found with ID: {}", id);
               throw new DataNotFoundException(
                       "Customer not found");
            })
                ;
        logger.debug("Customer fetched successfully with ID: {}", id);
        return customerResponse(c);
    }

    public List<CustomerResponseDTO> getByName(String name) {
        logger.info("CustomerResponseDTO-begin");
        List<Customer> customers = repository.findByName(name);
        if (customers.isEmpty()) {
            logger.info("customers details - Empty");
            return Collections.emptyList();
        }
        logger.debug("Mapping customers to DTO :{}", customers.size());
        List<CustomerResponseDTO> result = customers.stream()
                .map(this::customerResponse)
                .toList();
        logger.info("Successfully mapped customers");
        return result;
    }

    public CustomerResponseDTO getByEmail(String email) {
        logger.debug("Fetching customer with email: {}", email);
        Customer customer = repository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.error("Customer not found with email: {}", email);
                    return new DataNotFoundException(
                            "Customer not found with email: " + email);
                    });
        logger.debug("Customer fetched successfully for email: {}", email);
        return customerResponse(customer);

    }




    public Customer update(UUID id, Customer customer) {
        logger.debug("Updating fields: name={}, email={}",customer.getName(), customer.getEmail());
        Customer existing = repository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Customer not found for update with ID: {}", id);
                    throw new DataNotFoundException("Customer not found with ID: " + id);
                });

        logger.debug("Updating customer details for ID: {}", id);
        existing.setName(customer.getName());
        if (customer.getEmail() != null) {
            Optional<Customer> existingByEmail = repository.findByEmail(customer.getEmail());

            if (existingByEmail.isPresent() &&
                    !existingByEmail.get().getId().equals(id)) {
                logger.error("Email already exists: {}", customer.getEmail());
                throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
            }
        }
        existing.setEmail(customer.getEmail());
        existing.setAnnualSpend(customer.getAnnualSpend());
        if (customer.getLastPurchaseDate() != null &&
                customer.getLastPurchaseDate().isAfter(LocalDate.now())) {

            logger.error("Invalid lastPurchaseDate: {} for customer ID: {}",
                    customer.getLastPurchaseDate(), id);

            throw new ResponseStatusException( HttpStatus.BAD_REQUEST,
                    "Last purchase date cannot be in the future");
        }
        existing.setLastPurchaseDate(customer.getLastPurchaseDate());

        logger.debug("Customer updated successfully with ID: {}", id);

        return repository.save(existing);
    }

    public void delete(UUID id) {
        logger.debug("Request received to delete customer with ID: {}", id);
        if (!repository.existsById(id)) {
            logger.error("Customer not found for deletion with ID: {}", id);
            throw new DataNotFoundException("Customer not found with ID: " + id);
        }
        repository.deleteById(id);
        logger.info("Customer deleted successfully");
    }

    private CustomerResponseDTO customerResponse(Customer customer) {
        logger.debug("Converting Customer to CustomerResponseDTO for ID: {}", customer.getId());
        CustomerResponseDTO responseDTO = new CustomerResponseDTO();
        BeanUtils.copyProperties(customer, responseDTO);
        String tier = calculateTier(customer);
        responseDTO.setTier(tier);
        logger.debug("Customer converted successfully with ID: {} and Tier: {}",
                customer.getId(), tier);
        return responseDTO;
    }

    public String calculateTier(Customer customer) {
        logger.debug("Calculating tier for customer ID: {}", customer.getId());
        if (customer.getAnnualSpend() == null) {
            logger.debug("Annual spend is null. Assigning tier: Silver");
            return "Silver";
        }

        BigDecimal spend = customer.getAnnualSpend();
        LocalDate last = customer.getLastPurchaseDate();
        LocalDate now = LocalDate.now();

        logger.debug("Customer spend: {}, last purchase date: {}", spend, last);

        if (spend.compareTo(BigDecimal.valueOf(10000)) >= 0 &&
                last != null &&
                last.isAfter(now.minusMonths(6))) {
            logger.debug("Customer qualifies for Platinum tier");
            return "Platinum";
        }

        if (spend.compareTo(BigDecimal.valueOf(1000)) >= 0 &&
                spend.compareTo(BigDecimal.valueOf(10000)) < 0 &&
                last != null &&
                last.isAfter(now.minusMonths(12))) {
            logger.debug("Customer qualifies for Gold tier");
            return "Gold";
        }

        logger.debug("Customer qualifies for Silver tier");
        return "Silver";
    }

}