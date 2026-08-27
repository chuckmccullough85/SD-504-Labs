# Lab 12 — Testing REST APIs

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-12 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-12-1.0.jar`:

```bash
java -jar target/storefront-api-lab-12-1.0.jar
```

## Learning objectives

1. Place a test at the right level - unit, slice, or full application.
2. Write a slice test with @WebMvcTest and MockMvc, replacing collaborators with
   @MockitoBean.
3. Write an integration test with @SpringBootTest over a real socket.
4. Use a fixed Clock to make a time-dependent assertion exact.
5. Recognise the Boot 4 test changes that break tests copied from Boot 3 material.

## Lab focus

Run the pyramid, read it, and break the code on purpose

Understand what each level of the suite covers by running it, reading it, and then
introducing specific defects to see which level catches which - and which catches
nothing.

Parts:
  A. Run the suite and read the shape of it
  B. Read a slice test closely
  C. Break things and see which level notices
  D. Decide where a test belongs

Checkpoints - the instructor verifies each of these on every machine:
  CP12.1 (after step A1)  The full suite runs green, and the cost of each level is
      visible.
  CP12.2 (after step B1)  A slice test starts the web layer only and mocks its
      collaborator.
  CP12.3 (after step C1)  A deliberate defect fails exactly one test, at the level
      that owns it.

New in this lesson (inside the lab project zip):
  src/test/java/com/skilldev/storefront/StorefrontApiIntegrationTest.java
  src/test/java/com/skilldev/storefront/service/CatalogServiceTest.java
  src/test/java/com/skilldev/storefront/web/OrderValidationTest.java
  src/test/java/com/skilldev/storefront/web/ProductControllerTest.java

## Reinforcement path

Previous  Lesson 11: The API Contract - OpenAPI, Documentation and Versioning
Next      Lesson 13: Securing the API I - Spring Security Fundamentals

Before this lesson's lab will run:
  - Lessons 1 to 11 completed, with all experimental changes reverted.
  - The four test classes under src/test/java open in an editor.
  - A terminal in the project directory; the service does not need to be running.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-12 README supplied with the original course materials.
