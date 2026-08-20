# System overview

## Purpose

`auth-service` is a Spring Boot microservice that owns the local `users`
table (Postgres) and delegates identity/credential management to AWS
Cognito. It runs as one node in a small Eureka-based microservices system
(`eureka-server`, `api-gateway`, `auth-service`).

## Components

| Component | Responsibility | Evidence (path) |
| --- | --- | --- |
| `UserController` | REST CRUD for users: `GET/POST/PUT/DELETE /api/users` | `src/main/java/.../controller/UserController.java` |
| `GlobalExceptionHandler` | Maps `ResourceNotFoundException`, validation errors, and uncaught exceptions to JSON responses | `src/main/java/.../controller/GlobalExceptionHandler.java` |
| `UserServiceImpl` | Orchestrates: invite user in Cognito, then persist local `User` row | `src/main/java/.../service/UserServiceImpl.java` |
| `CognitoAuthServiceImpl` | AWS Cognito admin operations: invite, enable/disable, delete, update attributes/roles | `src/main/java/.../service/cognito/CognitoAuthServiceImpl.java` |
| `UserRepository` | Spring Data JPA repository for `User` | `src/main/java/.../repository/UserRepository.java` |
| `UserMapper` | MapStruct DTO↔entity mapping | `src/main/java/.../service/mapper/UserMapper.java` |
| Liquibase changelogs | Schema migrations, run on startup | `src/main/resources/liquibase/` |

## Runtime

- Language / framework: Java 17, Spring Boot 3.1.5, Spring Cloud 2022.0.4 (Eureka client only — no Spring Cloud Gateway/Config in this repo).
- How to run locally:
  - `./mvnw spring-boot:run` (or `mvnw.cmd` on Windows) with env vars `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS` set, an AWS CLI profile named `private-acc-profile` configured, and a reachable Eureka server (defaults to `localhost:8761` in `application-dev.yml`, `eureka-server:8761` in `application.yml`).
  - Or via Docker: `docker build . -t ngolik/auth-service` (build args mirror the DB env vars), or the full stack via the sibling `docker-compose.yml`, which also pulls `eureka-server` and `api-gateway` images from `ghcr.io/ngolik/`.
- Main entrypoint: `AuthServiceApplication.java`. Server port `8081`, context path `/auth/`. Actuator health at `/auth/service/health` (only `health` is exposed).

## Integrations

| System | Direction | Notes |
| --- | --- | --- |
| Postgres | bidirectional | Spring Data JPA + Liquibase (`spring.liquibase.change-log=classpath:/liquibase/master.xml`); no defaults for connection env vars. |
| AWS Cognito (Admin API) | outbound | `CognitoIdentityProviderClient` in `CognitoConfig.java`; region `eu-west-1`, pool `eu-west-1_SO2QlXsQe`, credentials via `ProfileCredentialsProvider("private-acc-profile")`. |
| Eureka server | outbound (registration) | `eureka.client.service-url.defaultZone`; differs between `application.yml` (Docker/prod) and `application-dev.yml` (local). |
| `api-gateway` | inbound (assumed) | Not called from this repo directly; routing/fronting is inferred from `docker-compose.yml` topology, not verified in code here. |

## Non-goals of this doc

Class-level inventories, full API catalogs, temporary spike notes.
