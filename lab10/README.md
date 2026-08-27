# Lab 10 — Error Handling and RFC 9457 Problem Details

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-10 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

> **Reinforcement note:** This lesson deliberately reuses the previous lab's source tree. The work is to inspect, predict, temporarily change, and verify existing behavior; no artificial code delta has been added.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-10-1.0.jar`:

```bash
java -jar target/storefront-api-lab-10-1.0.jar
```

## Learning objectives

1. Centralise error handling with @RestControllerAdvice instead of per-controller
   try/catch.
2. Produce RFC 9457 Problem Details bodies, and explain why a standard shape
   matters.
3. Choose between 400, 404, 406 and 409 from what actually went wrong.
4. Explain why a catch-all Exception handler is dangerous, and what to extend
   instead.
5. Hand authorisation failures back to Spring Security rather than answering them.

## Lab focus

Make every failure mode answer correctly

Exercise the four error paths this API can produce, read the advice that maps each
one, and reproduce the catch-all defect that turned a 406 and a 403 into 500s.

Parts:
  A. Produce four different failures
  B. Read the advice
  C. Reproduce the real defect
  D. Decide what a client is allowed to know

Checkpoints - the instructor verifies each of these on every machine:
  CP10.1 (after step A1)  Two different failures produce two different statuses and
      two distinct problem types.
  CP10.2 (after step B1)  The advice handles domain exceptions; the base class
      handles Spring's own.
  CP10.3 (after step C1)  A bare catch-all turns protocol outcomes into server
      errors.

New in this lesson (inside the lab project zip):
  (no new files - this lesson edits and runs what is already there)

## Reinforcement path

Previous  Lesson 9: Request Binding and Bean Validation
Next      Lesson 11: The API Contract - OpenAPI, Documentation and Versioning

Before this lesson's lab will run:
  - Lessons 1 to 9 completed, with @Valid restored in OrderController.
  - GlobalExceptionHandler.java and the exception/ package open in an editor.
  - The service running, and credentials alice / password.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-10 README supplied with the original course materials.
