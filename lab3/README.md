# Lab 03 — The REST Architectural Style and Resource Modelling

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-3 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-03-1.0.jar`:

```bash
java -jar target/storefront-api-lab-03-1.0.jar
```

## Learning objectives

1. Describe REST as an architectural style, and name the constraints that give it
   its properties.
2. Model a domain as resources addressed by URI, rather than as remote procedures.
3. Choose HTTP methods from the safety and idempotency guarantees they carry.
4. Choose status codes that let a client branch before parsing a body.
5. Recognise an RPC-shaped API wearing REST clothing, and correct it.

## Lab focus

Model the store as resources, and fix an API that did not

Produce the resource model that Lessons 4 to 10 implement, and develop the reflex
for spotting an RPC-shaped API by finding and correcting seven real faults in one.

Parts:
  A. Build the resource matrix
  B. Critique an RPC-shaped API
  C. Check the model against the running service
  D. Argue one design decision

Checkpoints - the instructor verifies each of these on every machine:
  CP3.1 (after step A1)  A completed resource matrix that the rest of the course
      implements.
  CP3.2 (after step B1)  Seven RPC-shaped endpoints identified and corrected.
  CP3.3 (after step C1)  The running service already matches the modelled status
      codes.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/web/ProductController.java
  src/main/java/com/skilldev/storefront/web/dto/ProductResponse.java
  src/main/java/com/skilldev/storefront/web/json/MoneySerializer.java
  src/main/resources/rest/resource-model.md
  src/main/resources/rest/rpc-api-to-fix.md

## Reinforcement path

Previous  Lesson 2: Spring Boot Core - Auto-configuration, Beans, Profiles and
Configuration Properties
Next      Lesson 4: The Product Resource with Spring Web MVC

Before this lesson's lab will run:
  - Lesson 1 completed - the service runs and answers on port 8080.
  - The files src/main/resources/rest/resource-model.md and rest/rpc-api-to-fix.md
    open in an editor.
  - Paper or a whiteboard; most of this lab is not typed.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-03 README supplied with the original course materials.
