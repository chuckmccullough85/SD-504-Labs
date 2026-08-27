# Lab 08 — Persistence with Spring Data JPA

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-8 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

> **Reinforcement note:** This lesson deliberately reuses the previous lab's source tree. The work is to inspect, predict, temporarily change, and verify existing behavior; no artificial code delta has been added.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-08-1.0.jar`:

```bash
java -jar target/storefront-api-lab-08-1.0.jar
```

## Learning objectives

1. Map an entity to a table with JPA annotations, and choose a sensible primary key.
2. Declare a Spring Data repository and explain why no implementation class exists.
3. Read the SQL Spring Data generated, and predict it before you see it.
4. Model a parent-child relationship and control how it is loaded.
5. State why the entity must not be the API representation, with evidence.

## Lab focus

Read the mapping, read the SQL, and change the schema

Turn the persistence layer from something that works into something the students can
predict - by reading the generated SQL, changing a mapping, and observing the
statement change.

Parts:
  A. Read the entities against the tables
  B. Watch the SQL Spring Data writes
  C. Change the mapping and prove the change
  D. Think about the parts that are not in the lab

Checkpoints - the instructor verifies each of these on every machine:
  CP8.1 (after step B1)  Hibernate generates the schema from the entity mappings.
  CP8.2 (after step B2)  A read is one select; placing an order cascades into two
      inserts.
  CP8.3 (after step C1)  A column rename changes the schema and not the API.

New in this lesson (inside the lab project zip):
  (no new files - this lesson edits and runs what is already there)

## Reinforcement path

Previous  Lesson 7: Creating Orders - POST, 201 Created, Location URIs and
Idempotency
Next      Lesson 9: Request Binding and Bean Validation

Before this lesson's lab will run:
  - Lessons 1 to 7 completed - orders can be placed and retrieved.
  - The entities in domain/ and the repositories in repo/ open in an editor.
  - The service stoppable and restartable from a terminal.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-08 README supplied with the original course materials.
