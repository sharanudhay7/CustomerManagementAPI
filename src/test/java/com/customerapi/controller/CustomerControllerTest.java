package com.customerapi.controller;

import com.customerapi.entity.Customer;
import com.customerapi.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CustomerControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CustomerRepository repository;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/customers";
    }

    @Test
    void testCreateCustomer() {

        Customer customer = new Customer();
        customer.setName("Saranya");
        customer.setEmail("saranya@test.com");

        ResponseEntity<Customer> response =
                restTemplate.postForEntity(getBaseUrl(), customer, Customer.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Saranya", response.getBody().getName());
    }

    @Test
    void testGetCustomerById() {

        Customer customer = new Customer();
        customer.setName("Test");
        customer.setEmail("test@gmail.com");

        Customer saved = repository.save(customer);

        ResponseEntity<String> response =
                restTemplate.getForEntity(getBaseUrl() + "/" + saved.getId(), String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("Test"));
    }

    @Test
    void testUpdateCustomer() {

        Customer customer = new Customer();
        customer.setName("Old");
        customer.setEmail("old@gmail.com");

        Customer saved = repository.save(customer);

        Customer updated = new Customer();
        updated.setName("New Name");
        updated.setEmail("old@gmail.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Customer> request = new HttpEntity<>(updated, headers);

        ResponseEntity<Customer> response =
                restTemplate.exchange(
                        getBaseUrl() + "/" + saved.getId(),
                        HttpMethod.PUT,
                        request,
                        Customer.class
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("New Name", response.getBody().getName());
    }

    @Test
    void testDeleteCustomer() {

        Customer customer = new Customer();
        customer.setName("Delete");
        customer.setEmail("delete@test.com");

        Customer saved = repository.save(customer);

        restTemplate.delete(getBaseUrl() + "/" + saved.getId());

        assertFalse(repository.findById(saved.getId()).isPresent());
    }

    @Test
    void testGetByName() {

        Customer customer = new Customer();
        customer.setName("SearchName");
        customer.setEmail("search@gmail.com");

        repository.save(customer);

        ResponseEntity<String> response =
                restTemplate.getForEntity(getBaseUrl() + "/search/by-name?name=SearchName", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("SearchName"));
    }

    @Test
    void testGetByEmail() {

        Customer customer = new Customer();
        customer.setName("EmailUser");
        customer.setEmail("email@test.com");

        repository.save(customer);

        ResponseEntity<String> response =
                restTemplate.getForEntity(getBaseUrl() + "/search/by-email?email=email@test.com", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("email@test.com"));
    }
}