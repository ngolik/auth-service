# Structure

```text
src/main/java/com/ngolik/authservice/
  AuthServiceApplication.java        Spring Boot entrypoint
  config/
    CognitoConfig.java                CognitoIdentityProviderClient bean (region + AWS profile)
    Constants.java                    Cognito attribute names, login regex, misc constants
    DatabaseConfiguration.java        @EnableJpaRepositories / @EnableJpaAuditing / @EnableTransactionManagement
    DataSourceLogger.java             Logs datasource info at startup
    SpringSecurityAuditorAware.java   JPA auditor resolved from X-User-Id header (no Spring Security context)
  controller/
    UserController.java               REST CRUD: /api/users
    GlobalExceptionHandler.java       @ControllerAdvice error mapping
  dto/
    UserDTO.java                      Request/response shape for user endpoints
  entity/
    AbstractAuditingEntity.java       Base class: createdBy/createdDate/lastModifiedBy/lastModifiedDate
    User.java                         users table
    Role.java                         roles table, many-to-many with User via user_roles
  repository/
    UserRepository.java               Spring Data JPA repository for User
  service/
    UserService.java / UserServiceImpl.java   Orchestrates invite (Cognito) + persist (Postgres)
    cognito/
      AuthService.java                 Interface for Cognito admin operations
      CognitoAuthServiceImpl.java      AWS SDK v2 Cognito admin calls (invite/enable/disable/delete/roles)
    mapper/
      EntityMapper.java                Generic MapStruct mapper contract
      UserMapper.java                  UserDTO <-> User
    exception/
      CognitoConflictException.java    Cognito "user already exists" case
      ResourceNotFoundException.java   404 case for missing local User

src/main/resources/
  application.yml                     Docker/prod profile: port 8081, context-path /auth/, eureka-server host
  application-dev.yml                 Local profile: eureka on localhost, verbose logging
  application.properties              Empty (unused)
  liquibase/master.xml                Root changelog, includes changelog/00000000000000_initial_schema.xml
  templates/                          google-form.html, index.html (static/templating assets, not wired to a controller)

src/test/java/com/ngolik/authservice/
  AuthServiceApplicationTests.java    Entirely commented out — no active tests today

.github/workflows/deploy.yml          Push-to-main: mvn package -> Docker build/push to ghcr.io -> SSH deploy + docker-compose up on EC2
docker-compose.yml                    eureka-server + api-gateway + auth-service stack (images pulled from ghcr.io/ngolik)
Dockerfile                            openjdk:17, copies target/*.jar, DB_* build args/env vars, exposes 8081
```
