# SD-504-WS — Programming Java REST and SOAP Web Services with Spring Boot

One Spring Boot service, grown incrementally across all twenty lessons. Nothing is thrown away between labs — lesson 20 ships the same project lesson 1 started.

## Prerequisites

| Requirement | Version | Notes |
|---|---|---|
| JDK | **25 (LTS)** — required | Source level is 25; JDK 17 and 21 will not build labs 2–20 |
| Maven | 3.9 or newer | `mvn -v` should report the same JDK |
| Database | none | H2 runs in-process; nothing to install |
| Application server | none | The JAR is its own server |
| Docker | optional | Required only for lab 20 (`spring-boot:build-image`) |

Verify your toolchain before starting:

```bash
java -version   # expect 25.x
mvn -v          # expect 3.9.x, same JDK
```

## Table of Contents

| Lab | Lesson | Topic |
|-----|--------|-------|
| [lab1](lab1/) | 1 | Modern Java Service Landscape and Environment Verification |
| [lab2](lab2/) | 2 | Spring Boot Core - Auto-configuration, Beans, Profiles and Configuration Properties |
| [lab3](lab3/) | 3 | The REST Architectural Style and Resource Modelling |
| [lab4](lab4/) | 4 | The Product Resource with Spring Web MVC |
| [lab5](lab5/) | 5 | JSON Representations with Jackson |
| [lab6](lab6/) | 6 | Content Negotiation and Multiple Representations |
| [lab7](lab7/) | 7 | Creating Orders - POST, 201 Created, Location URIs and Idempotency |
| [lab8](lab8/) | 8 | Persistence with Spring Data JPA |
| [lab9](lab9/) | 9 | Request Binding and Bean Validation |
| [lab10](lab10/) | 10 | Error Handling and RFC 9457 Problem Details |
| [lab11](lab11/) | 11 | The API Contract - OpenAPI, Documentation and Versioning |
| [lab12](lab12/) | 12 | Testing REST APIs |
| [lab13](lab13/) | 13 | Securing the API I - Spring Security Fundamentals |
| [lab14](lab14/) | 14 | Securing the API II - OAuth2 and JWT, Method Security, TLS and CORS |
| [lab15](lab15/) | 15 | XML Schema, WSDL, and SOAP Message Styles |
| [lab16](lab16/) | 16 | SOAP Interoperability from Spring Boot - Exposing and Consuming |
| [lab17](lab17/) | 17 | Consuming REST APIs - RestClient, WebClient and HTTP Interfaces |
| [lab18](lab18/) | 18 | Resilience and Performance |
| [lab19](lab19/) | 19 | Observability and Production Readiness |
| [lab20](lab20/) | 20 | Packaging, Deployment, and Capstone |

## Running any lab

```bash
cd labN
mvn spring-boot:run
```

Each lab also packages to a uniquely named executable JAR. For example:

```bash
cd lab8
mvn clean package
java -jar target/storefront-api-lab-08-1.0.jar
```

Then:

```bash
curl -s http://localhost:8080/actuator/health
curl -s http://localhost:8080/products
```

## Test credentials (labs 13 and later)

| User | Password | Roles |
|---|---|---|
| `alice` | `password` | CUSTOMER |
| `mgr` | `password` | CUSTOMER, MANAGER |

`GET /products` is public. Everything under `/orders` requires authentication; cancelling an order requires the MANAGER role.

## Spring profiles

| Profile | How to activate | What changes |
|---|---|---|
| *(none)* | default | HTTP Basic; live system clock |
| `demo` | `--spring.profiles.active=demo` | Clock frozen at `2026-01-02T03:04:05Z` for predictable `placedAt` timestamps |
| `jwt` | `--spring.profiles.active=jwt` | OAuth2 resource server; `POST /token` issues tokens |
