# Gemini Code Understanding

## Project Overview

This is a Spring Boot application written in Kotlin. It's a web application that uses Spring Web MVC and Spring Data JPA for database access. The project is built using Gradle.

## Building and Running

### Building the Project

To build the project, run the following command:

```bash
./gradlew build
```

### Running the Application

To run the application, use the following command:

```bash
./gradlew bootRun
```

### Running Tests

To run the tests, use the following command:

```bash
./gradlew test
```

## Development Conventions

*   **Language:** The primary language is Kotlin.
*   **Framework:** The application is built on the Spring Boot framework.
*   **Build Tool:** Gradle is used for dependency management and running tasks.
*   **Testing:** The project uses JUnit 5 for testing.
*   **Code Style:** The code follows standard Spring Boot and Kotlin conventions.

## Online Order System Design

This section outlines the design for a simple online order system.

### High-Level Architecture

The online order system will be built using a layered architecture:

*   **REST Controller:** A Spring MVC controller to handle HTTP requests for creating, retrieving, and managing orders.
*   **Service Layer:** A service layer to contain the business logic for managing orders.
*   **Repository Layer:** A Spring Data JPA repository to interact with the database.
*   **Entity:** A JPA entity to represent an order.

### API Endpoints

The following REST API endpoints will be provided:

*   `POST /orders`: Create a new order.
*   `GET /orders/{id}`: Retrieve a specific order by its ID.
*   `GET /orders`: Retrieve a list of all orders.
*   `PUT /orders/{id}`: Update an existing order.
*   `DELETE /orders/{id}`: Delete an order.

### Data Model

The `Order` entity will have the following attributes:

*   `id`: The unique identifier for the order (Long).
*   `customerName`: The name of the customer who placed the order (String).
*   `orderDate`: The date the order was placed (Date/Time).
*   `totalAmount`: The total amount of the order (BigDecimal).
*   `status`: The status of the order (e.g., "PENDING", "SHIPPED", "DELIVERED") (String).
*   `shippingAddress`: The shipping address for the order (Address).
    *Note: The `shippingAddress` will have a **one-to-one relationship** with the `Order` entity.*

The `Address` entity will have the following attributes:

*   `street`: The street address (String).
*   `city`: The city (String).
*   `state`: The state or province (String).
*   `zipCode`: The postal code (String).
*   `country`: The country (String).

### Database Setup

This project uses PostgreSQL as its database. You can run a local PostgreSQL instance using the following `docker-compose.yml` file:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:18.1
    container_name: order-system-db
    environment:
      POSTGRES_USER: user
      POSTGRES_PASSWORD: password
      POSTGRES_DB: orders
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

To start the database, run `docker-compose up -d`.

### Database Schema Management

The database schema is managed using [Liquibase](https://www.liquibase.org/). The changelog files are located in the `src/main/resources/db/changelog` directory. The schema will be automatically created/updated when the application starts.

### CI/CD

This project uses GitHub Actions for continuous integration. The following workflow will build the project and run the tests on every push to the `main` branch.

Create a file named `.github/workflows/build.yml` with the following content:

```yaml
name: Build and Test

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
    - uses: actions/checkout@v3
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'zulu'
    - name: Grant execute permission for gradlew
      run: chmod +x gradlew
    - name: Build with Gradle
      run: ./gradlew build
    - name: Run tests with Gradle
      run: ./gradlew test
```