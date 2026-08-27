# Lab 04 — The Product Resource with Spring Web MVC

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-4 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-04-1.0.jar`:

```bash
java -jar target/storefront-api-lab-04-1.0.jar
```

## Learning objectives

1. Turn a plain class into a REST resource with @RestController and @RequestMapping.
2. Map requests with @GetMapping and bind URI templates with @PathVariable.
3. Explain what @RestController changes compared with @Controller.
4. Return a domain object and let Spring serialise it, and know when that is not
   enough.
5. Verify the resource with curl and a browser, and read the status codes it
   returns.

## Lab focus

Read, call and extend the product resource

Make the Lesson 3 model executable - list the catalog, fetch one product by SKU, see
a 404 for one that does not exist - and then change the resource yourself and verify
the change on the wire.

Parts:
  A. Read the controller against the model
  B. Call the resource
  C. Change the resource and prove the change
  D. Read the routing back out

Checkpoints - the instructor verifies each of these on every machine:
  CP4.1 (after step B1)  GET /products returns the catalog as JSON with 200.
  CP4.2 (after step B2)  A known SKU is 200 and an unknown SKU is 404 with a
      standard error body.
  CP4.3 (after step C1)  A new endpoint written by the student answers correctly.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/web/GlobalExceptionHandler.java

## Reinforcement path

Previous  Lesson 3: The REST Architectural Style and Resource Modelling
Next      Lesson 5: JSON Representations with Jackson

Before this lesson's lab will run:
  - Lessons 1 to 3 completed - the service builds and runs, and the resource model
    is agreed.
  - ProductController.java and CatalogService.java open in an editor.
  - The service running on port 8080, plus a second terminal and a browser.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-04 README supplied with the original course materials.
