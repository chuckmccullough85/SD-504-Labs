# Lab 15 — XML Schema, WSDL, and SOAP Message Styles

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-15 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-15-1.0.jar`:

```bash
java -jar target/storefront-api-lab-15-1.0.jar
```

## Learning objectives

1. Design an XML Schema that constrains a message before any application code runs.
2. Explain contract-first design, and why the schema is authored before the Java.
3. Generate binding classes from a schema with the JAXB Maven plugin.
4. Read a WSDL and identify types, messages, portType, binding and service.
5. Describe document/literal and RPC/literal, and say which one modern services use.

## Lab focus

Author the contract, generate from it, and read what it produced

Work the contract-first cycle end to end - read and extend an XSD, regenerate the
binding classes from it, and find every change reflected in the WSDL the service
publishes.

Parts:
  A. Read the schema as a contract
  B. Generate the binding classes
  C. Change the contract and watch it propagate
  D. Read the WSDL, and place the styles

Checkpoints - the instructor verifies each of these on every machine:
  CP15.1 (after step A1)  The schema constrains the message, including a rule the
      REST API enforces in Java.
  CP15.2 (after step B1)  Binding classes are generated from the schema at build
      time.
  CP15.3 (after step C1)  A schema change produces a Java change with no Java
      written.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/soap/SoapConfig.java
  src/main/resources/xsd/products.xsd

## Reinforcement path

Previous  Lesson 14: Securing the API II - OAuth2 and JWT, Method Security, TLS and
CORS
Next      Lesson 16: SOAP Interoperability from Spring Boot - Exposing and Consuming

Before this lesson's lab will run:
  - Lessons 1 to 14 completed.
  - src/main/resources/xsd/products.xsd open in an editor.
  - The service buildable and runnable; the jwt profile is not needed for this
    lesson.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-15 README supplied with the original course materials.
