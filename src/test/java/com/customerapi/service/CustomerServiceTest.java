package com.customerapi.service;

import com.customerapi.dto.CustomerResponseDTO;
import com.customerapi.entity.Customer;
import com.customerapi.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class CustomerServiceTest {

    @Autowired
    private CustomerService service;

    @Autowired
    private CustomerRepository repository;

    @Test
    void testCreateCustomer() {

        Customer customer = new Customer();
        customer.setName("saranya");
        customer.setEmail("saran@tcs.com");

        Customer saved = service.create(customer);

        assertNotNull(saved.getId());
        assertEquals("saranya", saved.getName());
    }

    @Test
    void testGetCustomer() {

        Customer customer = new Customer();
        customer.setName("saran");
        customer.setEmail("sam@gmail.com");

        Customer saved = repository.save(customer);

        CustomerResponseDTO dto = service.get(saved.getId());

        assertEquals("saran", dto.getName());
    }

    @Test
    void testUpdateCustomer() {

        Customer customer = new Customer();
        customer.setName("Raj");
        customer.setEmail("raj@gmail.com");

        Customer saved = repository.save(customer);

        Customer update = new Customer();
        update.setName("Raj Updated");
        update.setEmail("raj@gmail.com");

        Customer result = service.update(saved.getId(), update);

        assertEquals("Raj Updated", result.getName());
    }

    @Test
    void testDeleteCustomer() {

        Customer customer = new Customer();
        customer.setName("Delete");
        customer.setEmail("delete@gmail.com");

        Customer saved = repository.save(customer);

        service.delete(saved.getId());

        assertFalse(repository.findById(saved.getId()).isPresent());
    }

    @Test
    void testSilverTier() {

        Customer customer = new Customer();
        customer.setAnnualSpend(new BigDecimal("500"));

        String tier = service.calculateTier(customer);

        assertEquals("Silver", tier);
    }

    @Test
    void testGoldTier() {

        Customer customer = new Customer();
        customer.setAnnualSpend(new BigDecimal("2000"));
        customer.setLastPurchaseDate(LocalDate.now().minusMonths(3));

        String tier = service.calculateTier(customer);

        assertEquals("Gold", tier);
    }

    @Test
    void testPlatinumTier() {

        Customer customer = new Customer();
        customer.setAnnualSpend(new BigDecimal("15000"));
        customer.setLastPurchaseDate(LocalDate.now().minusMonths(2));

        String tier = service.calculateTier(customer);

        assertEquals("Platinum", tier);
    }

    @Test
    void testInvalidEmail() {

        Customer customer = new Customer();
        customer.setName("Test");
        customer.setEmail("wrong-email");

        assertThrows(Exception.class, () -> {
            service.create(customer);
        });
    }
}