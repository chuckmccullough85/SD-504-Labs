# Lab 11 — The API Contract - OpenAPI, Documentation and Versioning

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-11 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-11-1.0.jar`:

```bash
java -jar target/storefront-api-lab-11-1.0.jar
```

## Learning objectives

1. Explain what a machine-readable API contract is for, and who consumes it.
2. Generate an OpenAPI 3 document from the code rather than maintaining one by hand.
3. Find the Bean Validation constraints from Lesson 9 reflected in the published
   schema.
4. Distinguish a breaking change from a compatible one, and choose a versioning
   strategy.
5. Compare OpenAPI with WSDL, ahead of meeting WSDL properly in Lesson 15.

## Lab focus

Publish the contract, then change it and watch it move

Fetch the generated OpenAPI document, find the Lesson 9 constraints inside it, then
make one compatible and one breaking change and observe both in the published
contract.

Parts:
  A. Fetch the contract
  B. Find Lesson 9 inside the contract
  C. Make one safe change and one breaking change
  D. Look ahead to WSDL

Checkpoints - the instructor verifies each of these on every machine:
  CP11.1 (after step A1)  The service publishes a machine-readable contract that
      nobody wrote by hand.
  CP11.2 (after step B1)  The Bean Validation constraints from Lesson 9 appear as
      schema facets.
  CP11.3 (after step C1)  A code change moves the published contract in the same
      build.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/config/OpenApiConfig.java

## Reinforcement path

Previous  Lesson 10: Error Handling and RFC 9457 Problem Details
Next      Lesson 12: Testing REST APIs

Before this lesson's lab will run:
  - Lessons 1 to 10 completed, with GlobalExceptionHandler restored.
  - OpenApiConfig.java open in an editor.
  - The service running, and a browser for Swagger UI.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-11 README supplied with the original course materials.
