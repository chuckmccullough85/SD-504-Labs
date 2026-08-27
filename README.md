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
| [lab1](lab1/) | 1 | Project bootstrap — Spring Boot app skeleton, embedded Tomcat, health indicator |
| [lab2](lab2/) | 2 | Auto-configuration — `@ConfigurationProperties`, profiles, multi-layer architecture skeleton |
| [lab3](lab3/) | 3 | First REST endpoint — `GET /products`, DTOs, JSON serialization, resource-modelling worksheets |
| [lab4](lab4/) | 4 | Error handling — `@ControllerAdvice`, RFC 9457 problem details, `GlobalExceptionHandler` |
| [lab5](lab5/) | 5 | Persistence bootstrap — H2 in-memory database, `data.sql` seed data, DataSource auto-configuration |
| [lab6](lab6/) | 6 | Content negotiation — XML and CSV representations, custom `HttpMessageConverter` |
| [lab7](lab7/) | 7 | Orders endpoint — `POST /orders`, `GET /orders/{id}`, `OrderController` |
| [lab8](lab8/) | 8 | JPA entities & repositories — `@Entity`, `@ManyToOne`, Spring Data JPA |
| [lab9](lab9/) | 9 | Bean Validation — custom `@ValidSku` annotation with `ConstraintValidator` |
| [lab10](lab10/) | 10 | Idempotency — `Idempotency-Key` header, safe `POST /orders` retries |
| [lab11](lab11/) | 11 | OpenAPI contract — `springdoc-openapi`, Swagger UI, `@Operation` annotations |
| [lab12](lab12/) | 12 | Testing pyramid — unit tests, `@WebMvcTest` slices, `@SpringBootTest` integration tests |
| [lab13](lab13/) | 13 | HTTP Basic security — `SecurityConfig`, Spring Security filter chain, role-based access |
| [lab14](lab14/) | 14 | JWT / OAuth2 — resource server, `JwtSecurityConfig`, `POST /token` |
| [lab15](lab15/) | 15 | SOAP contract-first — XSD schema, WSDL generation, `SoapConfig` |
| [lab16](lab16/) | 16 | SOAP endpoint & client — `ProductCatalogEndpoint`, `ProductCatalogSoapClient` |
| [lab17](lab17/) | 17 | HTTP client — `RestClient`, declarative HTTP interface, `ResilientCatalogClient` |
| [lab18](lab18/) | 18 | Scalability — virtual threads, response caching, paged `GET /products/paged` |
| [lab19](lab19/) | 19 | Production readiness — Actuator health / metrics / info, custom health indicator |
| [lab20](lab20/) | 20 | Containerization — OCI image via Cloud Native Buildpacks (`spring-boot:build-image`) |

## Running any lab

```bash
cd labN
mvn spring-boot:run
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
