# Lab 17 — Consuming REST APIs - RestClient, WebClient and HTTP Interfaces

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-17 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-17-1.0.jar`:

```bash
java -jar target/storefront-api-lab-17-1.0.jar
```

## Learning objectives

1. Choose between RestClient, WebClient and a declarative HTTP interface for a given
   case.
2. Call an API with RestClient, including error handling and typed collection
   responses.
3. Define a remote contract as a Java interface and let Spring generate the client.
4. Set connect and read timeouts, and explain what happens without them.
5. Contrast a REST client with the SOAP client from Lesson 16.

## Lab focus

Call the store API three ways, and see what a missing timeout costs

Build working clients with RestClient and with a declarative HTTP interface, handle
a remote failure deliberately, and observe the behaviour of a client whose timeouts
were never set.

Parts:
  A. Call the API imperatively
  B. Declare the contract as an interface
  C. Find out what a missing timeout costs
  D. Compare with the SOAP client

Checkpoints - the instructor verifies each of these on every machine:
  CP17.1 (after step A1)  A typed client calls the API and deserialises into
      records.
  CP17.2 (after step B1)  The declarative client is an interface with no
      implementation.
  CP17.3 (after step C1)  Timeouts are configured explicitly, with a Boot 4 type
      that moved.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/client/CallOutcome.java
  src/main/java/com/skilldev/storefront/client/ResilientCatalogClient.java
  src/main/java/com/skilldev/storefront/client/StoreApiClient.java
  src/main/java/com/skilldev/storefront/client/StoreClientException.java
  src/main/java/com/skilldev/storefront/client/StoreRestClient.java

## Reinforcement path

Previous  Lesson 16: SOAP Interoperability from Spring Boot - Exposing and Consuming
Next      Lesson 18: Resilience and Performance

Before this lesson's lab will run:
  - Lessons 1 to 16 completed, with /ws restored to permitAll.
  - StoreRestClient.java, StoreApiClient.java and StoreClientException.java open.
  - The service running on port 8080.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-17 README supplied with the original course materials.
