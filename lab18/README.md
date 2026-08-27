# Lab 18 — Resilience and Performance

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-18 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-18-1.0.jar`:

```bash
java -jar target/storefront-api-lab-18-1.0.jar
```

## Learning objectives

1. Decide when a retry is correct, and when it makes an outage worse.
2. Configure retry with exponential backoff and jitter using Spring Framework 7's
   RetryTemplate.
3. Add a read-through cache and explain when caching is safe.
4. Page a collection endpoint, and treat paging as a contract change.
5. Enable virtual threads on Java 25, and say what they do and do not fix.

## Lab focus

Make the service and its clients behave under stress

Add and verify the four resilience measures this project ships - retry with backoff,
caching, paging and virtual threads - and reason about when each is wrong.

Parts:
  A. Retry, correctly
  B. Cache the catalog
  C. Page the collection
  D. Turn on virtual threads

Checkpoints - the instructor verifies each of these on every machine:
  CP18.1 (after step A1)  A retry policy that backs off, jitters, and only retries
      what it should.
  CP18.2 (after step B1)  Three identical reads produce one database query.
  CP18.3 (after step C1)  The paged endpoint returns content plus the metadata a
      client needs to walk it.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/config/CacheConfig.java

## Reinforcement path

Previous  Lesson 17: Consuming REST APIs - RestClient, WebClient and HTTP Interfaces
Next      Lesson 19: Observability and Production Readiness

Before this lesson's lab will run:
  - Lessons 1 to 17 completed and the suite green.
  - ResilientCatalogClient.java, CatalogService.java and CacheConfig.java open.
  - The service running on port 8080.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-18 README supplied with the original course materials.
