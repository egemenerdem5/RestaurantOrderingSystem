# Restaurant Ordering System

An object-oriented Restaurant Ordering System developed in Java (Maven + JUnit 5) demonstrating clean architecture, SOLID principles, custom unchecked exception handling, and core design patterns.

## Architecture & Package Structure

- `com.restaurant.model` – Domain entities (`Menu`, `MenuItem`, `Food`, `Drink`, `Dessert`, `Customer`, `Order`, `OrderItem`, `OrderStatus`).
- `com.restaurant.payment` – **Strategy Pattern** for extensible payment processing (`PaymentStrategy`, `CreditCardPayment`, `CashPayment`, `PaymentReceipt`).
- `com.restaurant.observer` – **Observer Pattern** for decoupled order status notifications (`OrderObserver`, `KitchenObserver`, `CustomerNotificationObserver`).
- `com.restaurant.service` – Application orchestration (`RestaurantService`) using constructor-based Dependency Injection.
- `com.restaurant.exception` – Custom unchecked exception hierarchy rooted at `RestaurantException`.

## Key Design Decisions

- **SOLID Principles:**
    - **SRP:** Separate responsibilities across models, payment strategies, observers, and service orchestration.
    - **OCP:** New payment methods or observers can be added without modifying `RestaurantService` or `Order`.
    - **LSP:** `Food`, `Drink`, and `Dessert` cleanly substitute `MenuItem`.
    - **ISP & DIP:** High-level `RestaurantService` depends on abstractions (`PaymentStrategy`, `OrderObserver`) rather than concrete implementations.
- **Deterministic & Testable Design:** Dates (`LocalDate`) are injected as parameters rather than calling `LocalDate.now()`, ensuring repeatable unit tests.
- **Data Integrity:** `LinkedHashMap` preserves insertion order with $O(1)$ lookup; collections are exposed via `Collections.unmodifiableList`.

## Running Tests

Run all 28 JUnit 5 unit tests via IntelliJ (`src/test/java` → **Run 'All Tests'**) or Maven:

```bash
mvn test