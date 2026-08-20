# Architecture — auth-service

_Generated from repository analysis. See Evidence Appendix for source references._

## Overview

`auth-service` is a single-package Spring Boot 3.1.5 (Java 17) microservice
that owns a local `users` table in Postgres and delegates identity/credential
management to AWS Cognito. It registers with a Netflix Eureka service
registry (`pom.xml`: `spring-cloud-starter-netflix-eureka-client`) and is
deployed as one node in a small compose-based stack alongside `eureka-server`
and `api-gateway` (`docker-compose.yml`). This is a single Maven module — no
monorepo/workspace markers were found (only one `pom.xml`, at repo root).

## Repository Structure

```
auth-service/
├── src/main/java/com/ngolik/authservice/
│   ├── AuthServiceApplication.java   Spring Boot entrypoint
│   ├── config/                       Cognito client bean, JPA/auditing config, constants
│   ├── controller/                   REST controllers + global exception handling
│   ├── dto/                          Request/response DTOs
│   ├── entity/                       JPA entities (User, Role, auditing base class)
│   ├── repository/                   Spring Data JPA repositories
│   └── service/                      Business logic, Cognito integration (service/cognito), mappers, exceptions
├── src/main/resources/
│   ├── application.yml               Docker/prod profile
│   ├── application-dev.yml           Local dev profile
│   ├── application.properties        Empty, unused
│   ├── liquibase/                    Schema changelogs
│   └── templates/                    Static HTML (google-form.html, index.html) — not wired to any controller [INFERRED — verify]
├── src/test/java/                    One test class, entirely commented out — no active tests [NOT FOUND: active tests]
├── .github/workflows/deploy.yml      CI/CD: build, containerize, deploy to EC2
├── docker-compose.yml                eureka-server + api-gateway + auth-service stack
├── Dockerfile                        openjdk:17 runtime image
└── pom.xml                           Single Maven manifest (Spring Boot 3.1.5, Java 17)
```

## Components & Features

| Component | Responsibility | Evidence |
| --- | --- | --- |
| `UserController` | REST CRUD for local users | `src/main/java/com/ngolik/authservice/controller/UserController.java` |
| `GlobalExceptionHandler` | Maps `ResourceNotFoundException`, validation errors, and uncaught exceptions to JSON error bodies | `src/main/java/com/ngolik/authservice/controller/GlobalExceptionHandler.java` |
| `UserServiceImpl` | Invites the user in Cognito, then persists the local `User` row | `src/main/java/com/ngolik/authservice/service/UserServiceImpl.java` |
| `CognitoAuthServiceImpl` | AWS Cognito admin operations: invite, enable/disable, delete, update attributes/roles | `src/main/java/com/ngolik/authservice/service/cognito/CognitoAuthServiceImpl.java` |
| `UserRepository` | Spring Data JPA repository for `User` | `src/main/java/com/ngolik/authservice/repository/UserRepository.java` |
| `UserMapper` | MapStruct DTO↔entity mapping | `src/main/java/com/ngolik/authservice/service/mapper/UserMapper.java` |
| Liquibase changelogs | Startup schema migration | `src/main/resources/liquibase/master.xml`, `src/main/resources/liquibase/changelog/00000000000000_initial_schema.xml` |

The `README.md` is a 3-line stub (build/run command only) with no feature
claims to verify against the code.

**Gap:** despite the repo name and `jjwt-api`/`jjwt-impl`/`jjwt-jackson`
dependencies in `pom.xml`, no JWT issuing/validation code, `SecurityFilterChain`,
or `@EnableWebSecurity` configuration exists anywhere in `src/main`
`[NOT FOUND: authentication/authorization implementation]`. `SpringSecurityAuditorAware`
(`src/main/java/com/ngolik/authservice/config/SpringSecurityAuditorAware.java`)
reads the JPA auditor directly from an `X-User-Id` request header, not from a
Spring Security principal — there is no security context to read from.

## Exposed Interfaces

| Protocol | Path | Purpose | Evidence |
| --- | --- | --- | --- |
| REST | `GET /auth/api/users` | List all users | `controller/UserController.java` (context-path `/auth/` from `application.yml`) |
| REST | `GET /auth/api/users/{id}` | Get one user | `controller/UserController.java` |
| REST | `POST /auth/api/users` | Create user (invites in Cognito, then persists locally) | `controller/UserController.java`, `service/UserServiceImpl.java` |
| REST | `PUT /auth/api/users/{id}` | Update user | `controller/UserController.java` |
| REST | `DELETE /auth/api/users/{id}` | Delete user | `controller/UserController.java` |
| REST (actuator) | `GET /auth/service/health` | Health check | `src/main/resources/application.yml` (`management.endpoints.web.base-path`, `exposure.include: health`) |

No OpenAPI/Swagger/AsyncAPI spec, GraphQL schema, or gRPC/protobuf definitions
were found in the repo `[NOT FOUND: API spec]` — the table above is derived
directly from controller source, not a published contract.

## External Dependencies

| System | Direction | Mechanism | Evidence |
| --- | --- | --- | --- |
| Postgres | outbound | Spring Data JPA + JDBC (`spring.datasource.url` built from `DB_HOST`/`DB_PORT`/`DB_NAME` env vars) | `src/main/resources/application.yml`, `pom.xml` (`postgresql` driver) |
| AWS Cognito (Admin API) | outbound | AWS SDK v2 `CognitoIdentityProviderClient`, region `eu-west-1`, user pool `eu-west-1_SO2QlXsQe`, credentials via `ProfileCredentialsProvider("private-acc-profile")` | `src/main/java/com/ngolik/authservice/config/CognitoConfig.java` |
| Eureka server | outbound (registration) | `spring-cloud-starter-netflix-eureka-client`; target host differs per profile (`eureka-server:8761` in prod, `localhost:8761` in dev) | `pom.xml`, `src/main/resources/application.yml`, `application-dev.yml` |
| `api-gateway` | inbound (assumed) | Not called by this repo's code; inferred solely from co-location in `docker-compose.yml` | `docker-compose.yml` `[INFERRED — verify]` — no routing/gateway config exists in this repo, and `api-gateway`'s own repo was not analyzed in this run |

## Data & Persistence

- Storage: PostgreSQL (`org.postgresql:postgresql` driver, `PostgreSQLDialect` — `pom.xml`, `application.yml`).
- Schema managed by Liquibase, changelog at `src/main/resources/liquibase/master.xml`, including `changelog/00000000000000_initial_schema.xml`.
- JPA entities: `User` (`entity/User.java`, table `users`) and `Role` (`entity/Role.java`), linked many-to-many via a `user_roles` join table. Both connection strings (app + Liquibase) share the same `DB_*` env vars — no separate migration-user credentials.
- Auditing: `AbstractAuditingEntity` (`entity/AbstractAuditingEntity.java`) provides `createdBy`/`createdDate`/`lastModifiedBy`/`lastModifiedDate`, populated via `SpringSecurityAuditorAware` reading the `X-User-Id` header (see Gap above).

## Build, CI/CD & Deployment

**Classification: complex** — multi-step pipeline spanning build, containerization, secrets retrieval, and direct SSH-orchestrated deployment (not just lint/test).

Path from commit to running artifact (`.github/workflows/deploy.yml`, triggered on push to `main`):

1. Checkout, log in to `ghcr.io`.
2. Fetch DB credentials from AWS SSM Parameter Store.
3. `mvn clean package -DskipTests` (JDK 17).
4. `docker build` the image (DB_* passed as build args) and push to `ghcr.io/ngolik/auth-service:latest`.
5. Copy `docker-compose.yml` to an EC2 host over SSH; `docker pull` the `eureka-server`, `api-gateway`, `auth-service`, and `postgres` images; `docker-compose up -d` on the host.

There is no separate lint/test gate in CI — tests are explicitly skipped
(`-DskipTests`), consistent with the "no active tests" gap above.

Local run alternative: `./mvnw spring-boot:run` (needs `DB_*` env vars, an
AWS CLI profile named `private-acc-profile`, and a reachable Eureka server —
`Dockerfile`, `application-dev.yml`).

## Evidence Appendix

- Build/module system: `pom.xml`
- Entrypoint, layering: `src/main/java/com/ngolik/authservice/AuthServiceApplication.java` and package tree under it
- REST surface: `src/main/java/com/ngolik/authservice/controller/UserController.java`, `GlobalExceptionHandler.java`
- Cognito integration: `src/main/java/com/ngolik/authservice/config/CognitoConfig.java`, `service/cognito/AuthService.java`, `service/cognito/CognitoAuthServiceImpl.java`
- Persistence/auditing: `entity/User.java`, `entity/Role.java`, `entity/AbstractAuditingEntity.java`, `config/DatabaseConfiguration.java`, `config/SpringSecurityAuditorAware.java`
- Schema migrations: `src/main/resources/liquibase/master.xml`, `liquibase/changelog/00000000000000_initial_schema.xml`
- Runtime config: `src/main/resources/application.yml`, `application-dev.yml`, `application.properties` (empty)
- Containerization: `Dockerfile`, `docker-compose.yml`
- CI/CD: `.github/workflows/deploy.yml`
- Test coverage: `src/test/java/com/ngolik/authservice/AuthServiceApplicationTests.java` (fully commented out)
- Absence of auth implementation: no matches for `Jwt`, `SecurityFilterChain`, `@EnableWebSecurity` anywhere under `src/`
