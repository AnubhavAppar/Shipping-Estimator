# E-Commerce Shipping Charge Estimator

## Overview

The E-Commerce Shipping Charge Estimator is a RESTful application built with Java and Spring Boot. It simulates a B2B e-commerce marketplace (similar to Flipkart or Amazon, but tailored for Kirana stores). The application enables calculating the shipping charge for delivering goods from sellers to customers (Kirana stores), efficiently finding the nearest drop-off warehouse, and factoring in transport modes, distances, and varying delivery speeds.

## Problem Context

In a typical B2B flow:
1. A **Customer** (Kirana store) places an order for a **Seller**'s **Product**.
2. The **Seller** drops the product off at the nearest active **Warehouse**.
3. The items are then shipped from the warehouse to the customer's location.

Shipping charges are calculated based on:
- **Delivery Speed**: `STANDARD` vs. `EXPRESS` (where EXPRESS has an extra charge per kg).
- **Transport Mode**: Automatically determined by the distance between the Warehouse and the Customer (`AEROPLANE` for >500km, `TRUCK` for 100-500km, `MINI_VAN` for 0-100km).
- **Distance**: Calculated dynamically based on latitude and longitude coordinates using the Haversine formula.

## Features & Core Entities

The system manages the following core entities:
- **Customer**: Represents the Kirana stores, storing details including their geolocation (`latitude`, `longitude`).
- **Seller**: Vendors selling products anywhere in the country.
- **Product**: Items sold by sellers, containing attributes like `weight` and `dimensions`.
- **Warehouse**: Drop-off locations across the marketplace with geolocations.

### Key Highlights:
- **Modular Architecture**: Layered architecture (Controllers, Services, Repositories).
- **Design Patterns**: Utilizes Strategy Design Pattern (implied/used for extensible calculation of transport modes and delivery speed logic) to make the code maintainable.
- **Robust Exception Handling**: A `@ControllerAdvice` handles edge cases like missing dimensions, unsupported locations, or unlocatable warehouses.
- **Caching**: Configured to cache specific reads for faster access (e.g., nearest warehouse retrieval).
- **Unit & Integration Testing**: Comprehensive tests implemented to validate business rules and API endpoints.

## Tech Stack
- **Framework**: Java 17+, Spring Boot
- **Build Tool**: Maven
- **Database**: H2 (In-memory) / PostgreSQL (Configurable via `application.properties`)
- **Testing**: JUnit 5, Mockito

---

## API Documentation

All API endpoints return standard JSON response structures. Below are the key APIs exposed by the application.

### 1. Get Nearest Warehouse for a Seller
Given a seller and product, it returns the nearest active warehouse where the seller can drop off the items.

**Endpoint**: `GET /api/v1/warehouse/nearest`

**Sample Request**:
```http
GET /api/v1/warehouse/nearest?sellerId=123&productId=456
```

**Sample Response**:
```json
{
  "success": true,
  "data": {
    "warehouseId": 789,
    "warehouseName": "BLR_Warehouse",
    "warehouseLocation": {
      "lat": 12.99999,
      "lng": 37.923273
    },
    "distanceFromSellerKm": 15.6
  }
}
```

### 2. Get Shipping Charge from a Known Warehouse
Calculates the shipping charge based on distance, transport mode, and weight from a specific warehouse to a customer.

**Endpoint:** `GET /api/v1/shipping-charge`

**Sample Request**:
```http
GET /api/v1/shipping-charge?warehouseId=789&customerId=456&productId=101&deliverySpeed=STANDARD
```

**Sample Response**:
```json
{
  "success": true,
  "data": {
    "shippingCharge": 150.00,
    "breakdown": {
      "baseCharge": 10.0,
      "transportCharge": 140.0,
      "distanceKm": 125.0,
      "transportMode": "TRUCK",
      "deliverySpeed": "STANDARD",
      "weightKg": 10.0
    }
  }
}
```

### 3. Calculate End-to-End Shipping Charges
Combines the logic of finding the nearest warehouse and computing the final shipping charge from that warehouse to the customer.

**Endpoint:** `POST /api/v1/shipping-charge/calculate`

**Sample Request**:
```json
{
  "sellerId": 123,
  "customerId": 456,
  "productId": 789,
  "deliverySpeed": "EXPRESS"
}
```

**Sample Response**:
```json
{
  "success": true,
  "data": {
    "shippingCharge": 180.00,
    "nearestWarehouse": {
      "warehouseId": 789,
      "warehouseLocation": {
        "lat": 12.99999,
        "lng": 37.923273
      }
    },
    "breakdown": { ... }
  }
}
```

---

## Setup & Run Instructions

### Prerequisites
- JDK 17 or higher
- Maven 3.8+

### 1. Clone the repository
```bash

cd jumbotail-java
```

### 2. Build the project
```bash
mvn clean install
```

### 3. Run the application
```bash
mvn spring-boot:run
```
By default, the application will run on `http://localhost:8080`.

### 4. Run Tests
To execute both unit and integration tests:
```bash
mvn test
```

## System Rules & Pricing Logic Reference

**Delivery Speed Assumptions:**
- **Standard**: Rs 10 minimum standard courier charge + calculated distance charge.
- **Express**: Rs 10 standard courier charge + Rs 1.2 per Kg Extra + calculated distance charge.

**Transport Mode Logic:**
- **0 - 100 Km**: `MINI_VAN` (3 Rs per km per kg)
- **100+ - 500 Km**: `TRUCK` (2 Rs per km per kg)
- **500+ Km**: `AEROPLANE` (1 Rs per km per kg)
