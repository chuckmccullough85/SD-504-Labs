# Lab 13 — Securing the API I - Spring Security Fundamentals

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-13 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-13-1.0.jar`:

```bash
java -jar target/storefront-api-lab-13-1.0.jar
```

## Learning objectives

1. Describe what happens the moment Spring Security is on the classpath, and why
   that default is right.
2. Write a SecurityFilterChain that opens some endpoints and closes others.
3. Distinguish authentication from authorisation, and 401 from 403.
4. Store credentials with a delegating password encoder, and explain the stored
   prefix.
5. Justify disabling CSRF for this API, and say when that justification stops
   holding.

## Lab focus

Close the service, then open exactly what should be open

See the effect of adding security with no configuration, then write and verify the
rules that make the catalog public and the orders private - and produce a 401 and a
403 deliberately.

Parts:
  A. Watch the default lock everything
  B. Open the catalog and close the orders
  C. Produce a 403, and tell it apart from a 401
  D. Justify the decisions you did not make

Checkpoints - the instructor verifies each of these on every machine:
  CP13.1 (after step A1)  With security on the classpath and no configuration,
      everything is closed.
  CP13.2 (after step B2)  The catalog is public and the orders are not.
  CP13.3 (after step C1)  An authenticated user without the required role gets 403,
      not 401.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/exception/OrderNotCancellableException.java
  src/main/java/com/skilldev/storefront/security/AccessDeniedAdvice.java
  src/main/java/com/skilldev/storefront/security/SecurityConfig.java
  src/test/java/com/skilldev/storefront/security/OrderSecurityTest.java

## Reinforcement path

Previous  Lesson 12: Testing REST APIs
Next      Lesson 14: Securing the API II - OAuth2 and JWT, Method Security, TLS and
CORS

Before this lesson's lab will run:
  - Lessons 1 to 12 completed and the suite green.
  - SecurityConfig.java open in an editor.
  - A terminal with curl, and the ability to rebuild and restart the service.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-13 README supplied with the original course materials.
