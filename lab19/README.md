# Lab 19 — Observability and Production Readiness

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-19 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

> **Reinforcement note:** This lesson deliberately reuses the previous lab's source tree. The work is to inspect, predict, temporarily change, and verify existing behavior; no artificial code delta has been added.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-19-1.0.jar`:

```bash
java -jar target/storefront-api-lab-19-1.0.jar
```

## Learning objectives

1. Expose Actuator endpoints deliberately, and secure the ones that are not public.
2. Distinguish liveness from readiness, and explain what an orchestrator does with
   each.
3. Write a health indicator that can actually fail, and prove it does.
4. Record a business metric next to the business operation, and read it back.
5. Externalise configuration and keep secrets out of the artefact.

## Lab focus

Make the service explain itself, then break it on purpose

Read the operational surface of the service, find the business metric, and
deliberately break the custom health check so the aggregate status flips - proving
the check is real.

Parts:
  A. Read the operational surface
  B. Find the business metric
  C. Break the health check on purpose
  D. Externalise the configuration

Checkpoints - the instructor verifies each of these on every machine:
  CP19.1 (after step A1)  The health endpoint reports built-in components and one
      written for this application.
  CP19.2 (after step B1)  A business metric is recorded and readable.
  CP19.3 (after step C2)  A failing custom check flips the aggregate status and the
      HTTP status code.

New in this lesson (inside the lab project zip):
  (no new files - this lesson edits and runs what is already there)

## Reinforcement path

Previous  Lesson 18: Resilience and Performance
Next      Lesson 20: Packaging, Deployment, and Capstone

Before this lesson's lab will run:
  - Lessons 1 to 18 completed.
  - CatalogHealthIndicator.java, OrderService.java and application.yml open.
  - The service running, and credentials alice / password for the protected
    endpoints.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-19 README supplied with the original course materials.
