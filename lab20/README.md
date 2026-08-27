# Lab 20 — Packaging, Deployment, and Capstone

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-20 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-20-1.0.jar`:

```bash
java -jar target/storefront-api-lab-20-1.0.jar
```

## Learning objectives

1. Explain the layout of an executable JAR and why its layers matter for image
   builds.
2. Describe the container path - buildpacks or a layered Dockerfile - and what each
   costs.
3. Summarise everything the service acquired across twenty lessons.
4. Compare REST and SOAP on one operation from measurements you took yourself.
5. Choose a style for a given scenario and defend the choice.

## Lab focus

Package it, and then decide what you would build

Inspect the artefact the course has been building, review the path to a container
image, and complete the REST-versus-SOAP decision worksheet using measurements taken
from the running service.

Parts:
  A. Inspect the artefact
  B. Review the container path
  C. The capstone comparison
  D. Close the loop

Checkpoints - the instructor verifies each of these on every machine:
  CP20.1 (after step A1)  The final build is green and the artefact is layered for
      efficient images.
  CP20.2 (after step B1)  A layered Dockerfile that copies each layer separately.
  CP20.3 (after step C1)  The comparison, filled in from measurements rather than
      opinion.

New in this lesson (inside the lab project zip):
  src/main/resources/rest/decision-worksheet.md

## Reinforcement path

Previous  Lesson 19: Observability and Production Readiness
Next      (none - this is the last lesson of the course)

Before this lesson's lab will run:
  - Lessons 1 to 19 completed, with data.sql restored and the service healthy.
  - src/main/resources/rest/decision-worksheet.md open.
  - The byte counts recorded in Lesson 16 to hand.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-20 README supplied with the original course materials.
