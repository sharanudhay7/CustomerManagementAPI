# Customer Management API

## Overview

This project is a Spring Boot RESTful service used to manage customer data.
It supports basic CRUD operations and calculates the customer membership tier dynamically based on annual spend and recent purchase activity.

The application uses an in-memory H2 database for local testing.

---

## Technologies Used

* Java
* Spring Boot
* Spring Data JPA 
* H2 Database
* Maven
* OpenAPI / Swagger

---

## How to Build and Run

### Build the application

```
mvn clean install
```

### Run the application

```
mvn spring-boot:run
```

Application will start on:

```
http://localhost:8080
```

---

## API Endpoints

### Create Customer

POST /customers

Sample Request:

```
{
  "name": "saran",
  "email": "saran@gmail.com",
  "annualSpend": 5000,
  "lastPurchaseDate": "2026-03-18"
}
```

---

### Get Customer by Id

GET /customers/{id}

Example:

```
GET /customers/7c9c1c2b-9b1d-4d55-bc1e-111111111111
```

---

### Get Customers by Name

GET /customers/search/by-name?name=saran

---

### Get Customer by Email

GET /customers/search/by-email?email=[saran@gmail.com]

---

### Update Customer

PUT /customers/{id}

Sample Request:

```
{
  "name": "saran Updated",
  "email": "saran@gmail.com",
  "annualSpend": 9000,
  "lastPurchaseDate": "2025-02-15"
}
```

---

### Delete Customer

DELETE /customers/{id}

---

## Membership Tier Logic

Tier is calculated dynamically when retrieving customer details.

* Silver → annualSpend < 1000
* Gold → annualSpend ≥ 1000 and purchase within last 12 months
* Platinum → annualSpend ≥ 10000 and purchase within last 6 months

The tier value is not stored in the database.

---

## H2 Database Console

Access H2 console at:

```
http://localhost:8080/h2-console
```

Use the following details:

```
JDBC URL: jdbc:h2:mem:testdb  
Username: sa  
Password: (leave empty)
```

---

## Assumptions

* Customer email is validated using basic format validation.
* Customer name is not unique; multiple customers can have the same name.
* Customer ID is generated automatically by the system.
* Membership tier is calculated at runtime and not persisted.
* H2 database is used only for local development and testing.

---

## OpenAPI Documentation

Swagger UI can be accessed at:

```
http://localhost:8080/swagger-ui.html
```

---
