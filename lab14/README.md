# Lab 14 — Securing the API II - OAuth2 and JWT, Method Security, TLS and CORS

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-14 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-14-1.0.jar`:

```bash
java -jar target/storefront-api-lab-14-1.0.jar
```

## Learning objectives

1. Explain what a bearer token is, what a resource server does with it, and what it
   does not do.
2. Read a JWT's three segments and describe what each contains.
3. Run the same API as an OAuth2 resource server without changing any controller.
4. Authorise on the operation with @PreAuthorize rather than on the URL.
5. State what changes when a SOAP endpoint must be secured instead of a REST one.

## Lab focus

Swap the whole authentication mechanism without touching a controller

Run the identical API as an OAuth2 resource server, mint and decode a token, and
prove that the role-based rule on OrderService.cancel behaves the same under both
mechanisms.

Parts:
  A. Start the same JAR as a resource server
  B. Mint a token and read it
  C. Prove authorisation is unchanged
  D. Name what the lab is not doing

Checkpoints - the instructor verifies each of these on every machine:
  CP14.1 (after step A1)  The same artefact rejects the credentials that worked
      under the other profile.
  CP14.2 (after step B1)  A token is issued, and its claims are readable by anyone.
  CP14.3 (after step C1)  The role rule behaves identically whether the role came
      from a user store or a token claim.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/security/JwtSecurityConfig.java
  src/main/java/com/skilldev/storefront/web/TokenController.java

## Reinforcement path

Previous  Lesson 13: Securing the API I - Spring Security Fundamentals
Next      Lesson 15: XML Schema, WSDL, and SOAP Message Styles

Before this lesson's lab will run:
  - Lessons 1 to 13 completed, with the filter chain restored and working.
  - JwtSecurityConfig.java and TokenController.java open in an editor.
  - The service stopped, so it can be restarted under a different profile.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-14 README supplied with the original course materials.
