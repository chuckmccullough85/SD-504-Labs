# Storefront API — SD-504-WS lab project

One Spring Boot service, grown across all twenty lessons of *Programming Java
REST and SOAP Web Services with Spring Boot*. Nothing here is a toy that gets
thrown away at the next lesson: Lesson 20 ships the same project Lesson 1
started.

## What you need

| | |
|---|---|
| JDK | **25 (LTS)** — required. The source level is 25, so 17 and 21 will *not* build it. |
| Maven | 3.9 or newer |
| Database | none — H2 runs in memory |
| Application server | none — the JAR is the server |

Check the toolchain before Lesson 1:

```bash
java -version      # expect 25.x - 17 and 21 will NOT build this project
mvn -v             # expect 3.9.x, and the same JDK
```

## Run it

```bash
mvn spring-boot:run
# or
mvn clean package
java -jar target/storefront-api-1.0.jar
```

Then:

```bash
curl -s http://localhost:8080/products
curl -s http://localhost:8080/actuator/health
```

## The two profiles

| Profile | Command | What changes |
|---|---|---|
| *(none)* | `java -jar target/storefront-api-1.0.jar` | HTTP Basic; real system clock |
| `demo` | `--spring.profiles.active=demo` | Clock frozen at `2026-01-02T03:04:05Z`, so `placedAt` is predictable |
| `jwt` | `--spring.profiles.active=jwt` | OAuth2 resource server instead of Basic; `POST /token` mints a token |

## Identities

| User | Password | Roles |
|---|---|---|
| `alice` | `password` | CUSTOMER |
| `mgr` | `password` | CUSTOMER, MANAGER |

Reads of `/products` are public. Everything under `/orders` requires
authentication, and cancelling requires MANAGER.

## What is where

```
src/main/java/com/skilldev/storefront/
  StorefrontApplication.java        L1   the whole application
  config/                           L2   typed properties, profiles, converters, OpenAPI
  web/                              L4-L11  controllers, DTOs, error handling, CSV
  domain/  repo/                    L8   entities and Spring Data repositories
  service/                          L4-L7   the layer both REST and SOAP call
  validation/                       L9   the @ValidSku custom constraint
  security/                         L13-L14  HTTP Basic, then OAuth2/JWT
  soap/                             L15-L16  Spring WS endpoint, config and client
  client/                           L17-L18  RestClient, HTTP interface, retry
  observability/                    L19  the custom health indicator
src/main/resources/
  application.yml                        all configuration
  data.sql                               the four-product catalog
  xsd/products.xsd                  L15  the SOAP contract — JAXB classes are GENERATED from this
  rest/*.md                         L3, L20  the modelling and decision worksheets
```

## The endpoints

| | |
|---|---|
| `GET /products` | JSON, XML or CSV depending on `Accept` |
| `GET /products/{sku}` | one product, or 404 |
| `GET /products/paged?page=&size=` | paged (Lesson 18) |
| `POST /orders` | 201 + `Location`; honours `Idempotency-Key` |
| `GET /orders/{id}` | one order |
| `POST /orders/{id}/cancel` | MANAGER only |
| `POST /ws` | SOAP endpoint |
| `GET /ws/products.wsdl` | the generated WSDL |
| `GET /v3/api-docs`, `/swagger-ui.html` | the generated OpenAPI contract |
| `GET /actuator/health`, `/info`, `/metrics` | operational endpoints |

## Tests

```bash
mvn test
```

18 tests across the three levels the course teaches in Lesson 12: plain unit
tests with no Spring context, `@WebMvcTest` slices with a mocked service, and
`@SpringBootTest` over a real socket.

## Notes for anyone maintaining this

The master sources carry `since:` markers — `// since:14` on a Java line, and
`<!-- since:15 --> ... <!-- /since -->` regions in `pom.xml`. They control which
lines appear in each lesson's snapshot, and `build_lesson_packs.py` strips them
before a student ever sees the file. The `pom.xml` regions matter most: without
them the security starter would be on the classpath from Lesson 1 and every
lesson before 13 would answer 401.
