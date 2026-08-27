# Lab 09 — Request Binding and Bean Validation

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-9 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

> **Reinforcement note:** This lesson deliberately reuses the previous lab's source tree. The work is to inspect, predict, temporarily change, and verify existing behavior; no artificial code delta has been added.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-09-1.0.jar`:

```bash
java -jar target/storefront-api-lab-09-1.0.jar
```

## Learning objectives

1. Apply Jakarta Bean Validation constraints to a request DTO.
2. Explain what @Valid does, and why constraints without it are inert.
3. Cascade validation into a nested collection, and recognise the failure when you
   forget.
4. Write a custom constraint with its own annotation and validator.
5. Verify that a 400 names every rejected field and the rule it violated.

## Lab focus

Constrain the order request, and make the failures useful

Prove that constraints are enforced before any application code runs, that
forgetting @Valid disables them silently, and that a well-built 400 tells a client
exactly what to fix.

Parts:
  A. Break every rule at once
  B. Find the rules in the code
  C. Turn the constraints off by accident
  D. Decide where a rule belongs

Checkpoints - the instructor verifies each of these on every machine:
  CP9.1 (after step A1)  A 400 reports every violated constraint, with the field
      path and the rule.
  CP9.2 (after step B2)  The custom constraint is one annotation plus one validator,
      used by name.
  CP9.3 (after step C1)  Removing @Valid disables every constraint, silently.

New in this lesson (inside the lab project zip):
  (no new files - this lesson edits and runs what is already there)

## Reinforcement path

Previous  Lesson 8: Persistence with Spring Data JPA
Next      Lesson 10: Error Handling and RFC 9457 Problem Details

Before this lesson's lab will run:
  - Lessons 1 to 8 completed - orders can be placed successfully.
  - OrderRequest.java, OrderLineRequest.java, ValidSku.java and SkuValidator.java
    open in an editor.
  - The service running, and credentials alice / password for the write calls.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-09 README supplied with the original course materials.
