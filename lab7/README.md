# Lab 07 — Creating Orders - POST, 201 Created, Location URIs and Idempotency

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-7 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-07-1.0.jar`:

```bash
java -jar target/storefront-api-lab-07-1.0.jar
```

## Learning objectives

1. Implement a write endpoint that returns 201 Created with a Location header.
2. Bind and validate a request body with @RequestBody and @Valid.
3. Build a Location URI from the current request rather than hardcoding it.
4. Explain why POST is not idempotent, and make a retry safe with an Idempotency-
   Key.
5. Verify that a replayed request returns the original resource rather than creating
   a second.

## Lab focus

Place an order, follow the Location, and survive a retry

Implement and verify the write side of the store - a 201 with a resolvable Location
- and then prove that a replayed request with an Idempotency-Key returns the
original order rather than creating a second one.

Parts:
  A. Place an order and read the response
  B. Follow the Location
  C. Make a retry safe
  D. Argue the status codes

Checkpoints - the instructor verifies each of these on every machine:
  CP7.1 (after step A1)  POST /orders returns 201 with a Location header and the
      created order.
  CP7.2 (after step B1)  The Location URI resolves to the order that was just
      created.
  CP7.3 (after step C2)  A replayed Idempotency-Key returns the original order
      rather than creating a second.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/web/OrderController.java
  src/main/java/com/skilldev/storefront/web/dto/OrderLineResponse.java
  src/main/java/com/skilldev/storefront/web/dto/OrderResponse.java

## Reinforcement path

Previous  Lesson 6: Content Negotiation and Multiple Representations
Next      Lesson 8: Persistence with Spring Data JPA

Before this lesson's lab will run:
  - Lessons 1 to 6 completed and the service running.
  - OrderController.java, OrderService.java and the DTOs in web/dto open in an
    editor.
  - Reads are public but writes require a credential - use alice with password
    `password`.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-07 README supplied with the original course materials.
