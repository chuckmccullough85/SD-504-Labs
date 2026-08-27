# Lab 05 — JSON Representations with Jackson

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-5 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-05-1.0.jar`:

```bash
java -jar target/storefront-api-lab-05-1.0.jar
```

## Learning objectives

1. Explain why the API representation must be a different type from the persistence
   entity.
2. Use a Java record as a DTO and describe what Jackson needs from it.
3. Control field naming, inclusion and ordering in the serialised output.
4. Write a custom serializer, and say when a custom serializer is the wrong tool.
5. Verify the exact bytes a client receives, rather than assuming them.

## Lab focus

Control exactly what reaches the client

Prove that the DTO - not the entity - decides the payload, by changing the
representation three ways and verifying each change in the bytes on the wire.

Parts:
  A. Find the two Product types
  B. Verify the money problem is real
  C. Change the representation three ways
  D. Decide when NOT to write a serializer

Checkpoints - the instructor verifies each of these on every machine:
  CP5.1 (after step A1)  The entity and the representation are separate types with
      separate concerns.
  CP5.2 (after step B1)  Money is serialised with two decimal places, including
      trailing zeros.
  CP5.3 (after step C1)  The payload field name changed without touching the
      database.

New in this lesson (inside the lab project zip):
  src/main/resources/data.sql

## Reinforcement path

Previous  Lesson 4: The Product Resource with Spring Web MVC
Next      Lesson 6: Content Negotiation and Multiple Representations

Before this lesson's lab will run:
  - Lessons 1 to 4 completed - GET /products answers with JSON.
  - ProductResponse.java, MoneySerializer.java and Product.java open in an editor.
  - The service running, and a second terminal with curl.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-05 README supplied with the original course materials.
