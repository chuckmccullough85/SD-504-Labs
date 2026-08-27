# Lab 06 — Content Negotiation and Multiple Representations

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-6 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-06-1.0.jar`:

```bash
java -jar target/storefront-api-lab-06-1.0.jar
```

## Learning objectives

1. Explain content negotiation, and how Accept and produces together select a
   representation.
2. Serve one resource as JSON and as XML without duplicating the handler method.
3. Write and register an HttpMessageConverter for a media type Spring does not know.
4. Use the Spring Boot 4 converter builder, and say why the older List-based methods
   were replaced.
5. Verify that an unsatisfiable Accept header produces 406 rather than a wrong body.

## Lab focus

Serve one resource three ways, and add a format Spring does not know

Get JSON, XML and CSV out of a single unchanged handler method by varying only the
Accept header, then prove that an unsatisfiable request fails cleanly with a 406.

Parts:
  A. Two representations from one method
  B. Add a media type Spring does not know
  C. Make the negotiation fail properly
  D. Decide what to publish

Checkpoints - the instructor verifies each of these on every machine:
  CP6.1 (after step A1)  One URI and one handler produce two different
      representations.
  CP6.2 (after step B2)  A custom converter serves a media type Spring has no
      support for.
  CP6.3 (after step C1)  An unsatisfiable Accept header produces 406, not 500 and
      not a wrong body.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/config/WebConfig.java
  src/main/java/com/skilldev/storefront/web/csv/ProductCsvConverter.java

## Reinforcement path

Previous  Lesson 5: JSON Representations with Jackson
Next      Lesson 7: Creating Orders - POST, 201 Created, Location URIs and
Idempotency

Before this lesson's lab will run:
  - Lessons 1 to 5 completed, with all Lesson 5 experiments reverted.
  - ProductCsvConverter.java and WebConfig.java open in an editor.
  - The service running on port 8080, and a second terminal with curl.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-06 README supplied with the original course materials.
