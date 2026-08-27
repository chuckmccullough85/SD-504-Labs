# Lab 16 — SOAP Interoperability from Spring Boot - Exposing and Consuming

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-16 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-16-1.0.jar`:

```bash
java -jar target/storefront-api-lab-16-1.0.jar
```

## Learning objectives

1. Expose a contract-first SOAP endpoint from the same Spring Boot service that
   serves REST.
2. Explain how a SOAP request is routed, and how that differs from URI-based
   routing.
3. Consume an existing SOAP service with WebServiceTemplate.
4. Secure a SOAP endpoint, and distinguish transport from message-level security.
5. Compare the two protocols on one operation, from observed evidence.

## Lab focus

Serve SOAP and REST from one service, then call both

Post a real SOAP envelope to the running service, consume the same operation with
WebServiceTemplate, and gather the evidence needed for the Lesson 20 comparison.

Parts:
  A. Call the SOAP endpoint by hand
  B. Consume it as a client
  C. Secure the SOAP endpoint
  D. Gather the comparison evidence

Checkpoints - the instructor verifies each of these on every machine:
  CP16.1 (after step A1)  The same running service answers SOAP alongside REST.
  CP16.2 (after step B2)  A Java client calls the SOAP service with no XML handling
      of its own.
  CP16.3 (after step C1)  The same filter chain protects the SOAP endpoint.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/soap/ProductCatalogEndpoint.java
  src/main/java/com/skilldev/storefront/soap/ProductCatalogSoapClient.java

## Reinforcement path

Previous  Lesson 15: XML Schema, WSDL, and SOAP Message Styles
Next      Lesson 17: Consuming REST APIs - RestClient, WebClient and HTTP Interfaces

Before this lesson's lab will run:
  - Lessons 1 to 15 completed, with the schema reverted to its original form.
  - ProductCatalogEndpoint.java, SoapConfig.java and ProductCatalogSoapClient.java
    open.
  - The service running on port 8080.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-16 README supplied with the original course materials.
