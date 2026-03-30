# E-commerce Order Engine Hackathon

This is a console-based e-commerce order engine built with Java Spring Boot and MySQL, simulating a distributed backend system.

## Features Implemented

- **Product Management**: Add products, update stock, view products, low stock alerts.
- **Multi-User Cart System**: Add/remove items, view cart, stock reservation.
- **Real-Time Stock Reservation**: Reserve stock on add, release on remove.
- **Concurrency Simulation**: Logical locking to prevent overselling.
- **Order Placement Engine**: Atomic operations with validation.
- **Payment Simulation**: Random success/failure with rollback.
- **Transaction Rollback System**: Undo on failure.
- **Order State Machine**: Status transitions (CREATED → PENDING_PAYMENT → PAID → SHIPPED → DELIVERED, FAILED, CANCELLED).
- **Discount & Coupon Engine**: 10% off >1000, 5% extra for qty>3, SAVE10 (10%), FLAT200 (₹200).
- **Inventory Alert System**: Alert for low stock (<5).
- **Order Management**: View all orders, filter by status.
- **Order Cancellation Engine**: Cancel orders, restore stock.
- **Return & Refund System**: Partial returns, update stock/total.
- **Event-Driven System**: Simulate events (ORDER_CREATED, PAYMENT_SUCCESS, etc.).
- **Inventory Reservation Expiry**: Not fully implemented (basic).
- **Audit Logging System**: Log all actions with timestamps.
- **Fraud Detection System**: Basic check for 3 orders in 1 minute.
- **Failure Injection System**: Random failures in operations.
- **Idempotency Handling**: Basic prevention of duplicate orders.

## Design Approach

- **Microservice Simulation**: Separate services (Product, Cart, Order, User) as Spring components.
- **Database**: Single MySQL database with tables for entities.
- **Concurrency**: ReentrantLock for stock operations.
- **CLI Menu**: Interactive console menu for all operations.
- **Assumptions**: Single user for simplicity (userId=1), basic coupon codes hardcoded.

## How to Run

1. Install Java 17, MySQL, Maven.
2. Create database: `ecommercedb`.
3. Update `application.properties` with DB credentials.
4. Run `mvn spring-boot:run`.
5. Use the CLI menu.

## Project Structure

- `src/main/java/com/ecommerce/`: Entities, repositories, services, main app.
- `src/main/resources/`: Application properties.

## Submission

Repository: [YourName]_Ecommerce_Order_Engine_Hackathon</content>
<parameter name="filePath">d:\Ecommerce\README.md