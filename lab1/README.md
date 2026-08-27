# Lab 01 — Modern Java Service Landscape and Environment Verification

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-1 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-01-1.0.jar`:

```bash
java -jar target/storefront-api-lab-01-1.0.jar
```

> **Repository note:** The original Lesson 1 package targeted Java 17 so students could compare supported JDKs. This GitHub collection standardizes every lab on Java 25; build this copy with JDK 25.

## Learning objectives

1. Describe what a "small service REST API" is, and why it is where most Java work
   sits today.
2. Explain what Spring Boot's auto-configuration does, and what the executable JAR
   replaces.
3. Verify an OpenJDK 21 and Maven toolchain, and state why the source level is 17.
4. Build and run the storefront service, and read its startup log line by line.
5. Reach the running service over HTTP and confirm it is healthy.

## Lab focus

Verify the toolchain, build the service, and prove it is running

Confirm every student has a working OpenJDK 21 and Maven toolchain, build the
storefront service into an executable JAR, run it, read the startup log, and reach
it over HTTP - so that no toolchain problem is discovered later in the week.

Parts:
  A. Verify the toolchain
  B. Build the executable JAR
  C. Run it, and read the startup log
  D. Reach the running service

Checkpoints - the instructor verifies each of these on every machine:
  CP1.1 (after step A1)  The JDK is 21 (or an accepted 17 / 25), and Maven agrees
      with it.
  CP1.2 (after step B1)  The project builds and all tests pass.
  CP1.3 (after step C1)  The service starts, and the log names the server and port.
  CP1.4 (after step D1)  The health endpoint answers UP over real HTTP.

New in this lesson (inside the lab project zip):
  README.md
  pom.xml
  src/main/java/com/skilldev/storefront/StorefrontApplication.java
  src/main/java/com/skilldev/storefront/domain/Product.java
  src/main/java/com/skilldev/storefront/observability/CatalogHealthIndicator.java
  src/main/java/com/skilldev/storefront/repo/ProductRepository.java
  src/main/resources/application.yml

## Reinforcement path

Previous  (none - this is the first lesson of the course)
Next      Lesson 2: Spring Boot Core - Auto-configuration, Beans, Profiles and
Configuration Properties

Before this lesson's lab will run:
  - OpenJDK 21 installed and on the PATH (17 or 25 also build the project).
  - Apache Maven 3.9 or newer, using the same JDK.
  - The storefront-api lab project unpacked, and a terminal open in its directory.
  - A browser, and curl for the command-line checks.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-01 README supplied with the original course materials.
