# Lab 02 — Spring Boot Core - Auto-configuration, Beans, Profiles and Configuration Properties

[Back to the course overview](../README.md)

This directory is the cumulative end-of-Lesson-2 snapshot of the Storefront API. Every earlier capability remains available so that this lesson can reuse it as evidence and build on it.

## Build and run

Use JDK 25 and Maven 3.9 or newer.

```bash
mvn clean package
mvn spring-boot:run
```

The executable artifact is `target/storefront-api-lab-02-1.0.jar`:

```bash
java -jar target/storefront-api-lab-02-1.0.jar
```

## Learning objectives

1. Read the auto-configuration report and explain why a given bean exists.
2. Declare a bean with @Bean and explain when Spring will not create one for you.
3. Bind typed configuration with @ConfigurationProperties instead of scattered
   @Value strings.
4. Use a profile to swap an implementation without changing the code that consumes
   it.
5. Predict what a configuration change will do before running it, then confirm.

## Lab focus

Read the report, bind the properties, and flip a profile

Replace belief with evidence: find in the auto-configuration report the decisions
that produced the running service, bind typed configuration and break it
deliberately, then switch a profile and observe a behaviour change in the HTTP
response.

Parts:
  A. Read the auto-configuration report
  B. Bind typed configuration, and break it on purpose
  C. Flip a profile and watch the behaviour change
  D. Trace one bean end to end

Checkpoints - the instructor verifies each of these on every machine:
  CP2.1 (after step A1)  The conditions report lists what auto-configuration
      decided, and why.
  CP2.2 (after step B2)  An invalid configuration value stops the application at
      startup.
  CP2.3 (after step C2)  A profile changes observable behaviour with no change to
      application code.

New in this lesson (inside the lab project zip):
  src/main/java/com/skilldev/storefront/config/CatalogConfig.java
  src/main/java/com/skilldev/storefront/config/StoreProperties.java
  src/main/java/com/skilldev/storefront/domain/OrderEntity.java
  src/main/java/com/skilldev/storefront/domain/OrderLineEntity.java
  src/main/java/com/skilldev/storefront/domain/OrderStatus.java
  src/main/java/com/skilldev/storefront/exception/OrderNotFoundException.java
  src/main/java/com/skilldev/storefront/exception/OutOfStockException.java
  src/main/java/com/skilldev/storefront/exception/ProductNotFoundException.java
  src/main/java/com/skilldev/storefront/repo/OrderRepository.java
  src/main/java/com/skilldev/storefront/service/CatalogService.java
  src/main/java/com/skilldev/storefront/service/OrderService.java
  src/main/java/com/skilldev/storefront/validation/SkuValidator.java
  src/main/java/com/skilldev/storefront/validation/ValidSku.java
  src/main/java/com/skilldev/storefront/web/dto/OrderLineRequest.java
  src/main/java/com/skilldev/storefront/web/dto/OrderRequest.java

## Reinforcement path

Previous  Lesson 1: Modern Java Service Landscape and Environment Verification
Next      Lesson 3: The REST Architectural Style and Resource Modelling

Before this lesson's lab will run:
  - Lesson 1 completed - the project builds and the service runs.
  - The executable JAR present at target/storefront-api-1.0.jar.
  - Two terminals available, and curl.

## Environment

OpenJDK 25 LTS, Spring Boot 4.1 on Spring Framework 7, Jakarta EE 11 namespace, Apache Maven 3.9 or newer, embedded Tomcat, and an in-memory H2 database. The labs are IDE-neutral.

---

Course guidance adapted from the authoritative SD-504-WS Lesson-02 README supplied with the original course materials.
