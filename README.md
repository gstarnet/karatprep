# Karat Interview Prep: Java 21 + Spring Boot 3

This repo is a practical interview-prep project for senior backend Java roles in financial eCommerce and payments. It uses Java 21 and Spring Boot 3.5.13 or newer, and favors realistic service code, testable design, and short examples that can be explained clearly in a Karat-style interview.

It is intentionally not a LeetCode repository. The examples focus on everyday backend work: joining request data, preventing duplicate side effects, validating batches, structuring Spring services, testing business rules, translating exceptions, and thinking about async events and retry safety.

## Project Structure

```text
pom.xml
core-java/
  pom.xml
  src/main/java/com/gstarnet/karatprep/
    core/               Runnable Java 21 examples with main methods
    data/               Small shared plain-Java data records
    karatstyle/         Focused practical exercises and solutions
  src/test/java/com/gstarnet/karatprep/
    core/
    karatstyle/
spring-boot/
  pom.xml
  src/main/java/com/gstarnet/karatprep/
    KaratInterviewPrepApplication.java
    spring/             Small Spring Boot payments/order service
      config/
      customer/
      events/
      order/
      payment/
      shared/
  src/test/java/com/gstarnet/karatprep/spring/
```

## Most Likely Interview Focus

- Explain idempotency: retries should return the same result without repeating side effects.
- Join two collections efficiently: build one lookup map, then do a single pass through the request data.
- Validate batch requests before doing work: fail fast with clear errors.
- Separate DTOs from domain objects: REST shapes can change without leaking into business logic.
- Keep service methods small: validation, lookup, decision, persistence, and event publishing should be easy to test.
- Know when to use `HashMap`, `HashSet`, `ConcurrentHashMap`, `Optional`, records, streams, and plain loops.
- Test business rules with unit tests and HTTP behavior with focused integration tests.

## Fast Prep Order

1. Read `spring/payment/PaymentAuthorizationService.java`.
2. Run `PaymentAuthorizationServiceTest`.
3. Read `spring/payment/PaymentController.java` and `ApiExceptionHandler.java`.
4. Run `PaymentControllerIntegrationTest`.
5. Review `karatstyle/PracticalExercises.java` and its tests.
6. Run a few core examples from `core/` with `mvn exec:java` or your IDE.

## Commands

Both Maven modules target Java 21 with `-Xlint:all` enabled. They also include the interview-platform libraries listed for the next environment:

- default JDK through Java 21.
- Guava.
- Apache Commons Lang.
- JUnit4 for platform-style tests, while the existing project tests remain on JUnit Jupiter.

Each module also has a default-package `public class Solution` with `public static void main(String[] args)` for environments that expect that exact entry point.

Run all tests:

```bash
mvn test
```

Run only the Core Java module:

```bash
mvn -pl core-java test
```

Run only the Spring Boot module:

```bash
mvn -pl spring-boot test
```

Run the Spring Boot app:

```bash
mvn -pl spring-boot spring-boot:run
```

Open Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

Open the generated OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Authorize a payment:

```bash
curl -s -X POST http://localhost:8080/payments/authorize \
  -H 'Content-Type: application/json' \
  -d '{"idempotencyKey":"idem-100","orderId":"order-100","customerId":"customer-1","amount":"42.50","currency":"USD"}'
```

Look up an order:

```bash
curl -s http://localhost:8080/orders/order-100
```

Validate a batch:

```bash
curl -s -X POST http://localhost:8080/payments/batches/validate \
  -H 'Content-Type: application/json' \
  -d '{"requests":[{"idempotencyKey":"a","orderId":"order-100","customerId":"customer-1","amount":"5.00","currency":"USD"}]}'
```

## Core Java Examples

The `core` package contains runnable classes with `main` methods:

- `JoinListsByIdExample`: joins orders with customers by building one lookup map.
- `DuplicateDetectionExample`: detects duplicates with a `HashSet`.
- `BusinessSortingExample`: sorts invoices by due date and amount.
- `RecordsForBusinessKeysExample`: uses records for immutable keys and DTOs.
- `EqualsHashCodeCorrectnessExample`: shows why map/set keys need stable equality.
- `LoopsVsStreamsExample`: compares loop and stream implementations for the same business task.
- `OptionalRepositoryContractExample`: uses `Optional` for a find-by-id contract.
- `ConcurrentCacheExample`: uses `ConcurrentHashMap` for shared in-memory cache access.
- `CompletableFutureLookupExample`: runs independent lookups in parallel with a warning about complexity.
- `ExceptionTranslationExample`: translates low-level failures into service-level exceptions.
- `TryWithResourcesExample`: closes stream resources reliably.
- `RaceConditionDemo`: demonstrates why shared mutable state needs protection.
- `GatewayThrottlingSolution`: solves per-domain gateway throttling with independent 5-second and 30-second windows.

## Spring Boot Examples

The Spring app provides a compact payment/order service:

- REST controller, service, repository layering.
- Swagger/OpenAPI documentation for every controller, including request URLs, payload schemas, backend problem framing, and the implemented solution.
- Request validation with Jakarta Validation.
- Global exception handling with useful error responses.
- Idempotent payment authorization endpoint.
- Order lookup endpoint.
- Batch validation endpoint.
- DTO/domain separation.
- Configuration properties through `PaymentProperties`.
- Lightweight readiness endpoint through `ReadinessController`.
- Async event publishing concept through a `DomainEventPublisher` abstraction backed by Spring events.

The repositories are in-memory on purpose. That keeps the interview focus on boundaries, behavior, and tests instead of database setup.

## Karat-Style Exercises

`karatstyle/PracticalExercises.java` contains 15 small business-framed exercises:

- Deduplicate incoming order IDs.
- Group payment events by order.
- Count statuses in a batch.
- Find missing customer IDs after lookup.
- Merge two result sets by ID.
- Sort invoices by due date then amount.
- Validate unique business keys.
- Make retry-safe processing with idempotency keys.
- Detect duplicate processing events.
- Build a lookup map once instead of repeated scanning.
- Refactor a large method into smaller methods.
- Compare loop vs stream implementations.
- Choose `HashMap` vs `ConcurrentHashMap`.
- Add a simple retry-aware helper.
- Model immutable requests/results with records.

Each method has a short note on what it demonstrates, why it matters in production, when it fits, when it is the wrong choice, and how to explain performance without hiding behind abstract notation.

## AI Productivity Note

AI coding tools can help draft tests, generate edge cases, and compare implementations, but the interview signal is still engineering judgment: clear contracts, simple designs, reliable behavior, and the ability to explain tradeoffs.
