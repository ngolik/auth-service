# Constraints

Hard rules for humans and AI. Prefer short bullets.

## Layout

`layout: spring-layers`

Classic Spring layering under `com.ngolik.authservice`:
`config / controller / dto / entity / repository / service`, with two
sub-packages under `service`: `service.cognito` (AWS Cognito integration,
behind the `AuthService` interface) and `service.mapper` (MapStruct
mappers extending `EntityMapper<D, E>`) and `service.exception` (custom
exceptions). Put `layout: spring-layers` in feature briefs instead of
repeating this list.

## Never

- Persist a local `User` (`UserRepository.save`) without going through
  `AuthService.inviteUser` first for new users — `UserServiceImpl.createUser`
  always invites in Cognito before saving locally. Don't silently decouple
  the two unless the feature explicitly calls for it.
- Assume Cognito calls and the local DB write share a transaction —
  `CognitoAuthServiceImpl` is `@Transactional(propagation = NOT_SUPPORTED)`,
  so a Cognito success followed by a DB failure will not roll back Cognito.
- Assume authentication/authorization is implemented. `jjwt-*` dependencies
  are present in `pom.xml` but unused — there is no `SecurityFilterChain`,
  `@EnableWebSecurity`, or JWT issuing/validation code anywhere in `src/main`.
- Invent missing requirements; use gap markers instead.
- Silently change major framework versions (Decision Drift).
- Repeat the full layer list in a brief when `layout:` already names it.

## Always

- Follow Decision Drift: if stack/version/API decisions change, update
  architecture and/or plan in the same change.
- Non-trivial features: brief → architecture → impl plan → review before push.
- Treat the `X-User-Id` request header as the JPA auditor identity —
  `SpringSecurityAuditorAware` reads that header directly, not a Spring
  Security principal (there is no security context to read from yet).

## Security / data

- No secrets in `docs/ai-context/` or cost summaries.
- AWS credentials resolve via the `private-acc-profile` CLI profile
  (`CognitoConfig.java`) — never hardcode keys; local runs need that
  profile configured.
- DB connection is fully env-driven (`DB_HOST`, `DB_PORT`, `DB_NAME`,
  `DB_USER`, `DB_PASS`); `application.properties` is intentionally empty.

## Testing

- Build/test tool: Maven wrapper (`./mvnw` / `mvnw.cmd`).
- **Gap:** the only test class, `AuthServiceApplicationTests`, is entirely
  commented out — there are currently no active tests in this repo. Don't
  assume `mvn test` exercises any behavior until this is fixed.

## Delivery

- Briefs: `docs/briefs/<slug>.md`
- Architecture: `docs/architecture/<slug>.md` (thin unless `complexity: high`)
- Impl plans: `docs/impl-plans/<slug>.md`
- Cost log: `docs/ai-context/delivery-log.md`

## Default verification commands

- Build: `./mvnw clean package -DskipTests` (matches `.github/workflows/deploy.yml`)
- Test: `./mvnw test` (no active tests today — see Testing gap above)
- Run locally: `./mvnw spring-boot:run` with `DB_*` env vars set and AWS profile configured

## Review defaults

- Default gate: `pre-push-review` (lightweight, diff-scoped) per the
  engineering playbook. `deep-review` is opt-in only, invoked explicitly.
- CI (`.github/workflows/deploy.yml`) builds and deploys straight to EC2 on
  push to `main` — there is no separate CI test/lint gate today. Treat
  `main` pushes as effectively deploy-triggering.
