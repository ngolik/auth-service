# Glossary

| Term | Meaning in this product | Avoid confusing with |
| --- | --- | --- |
| User (local) | A row in the Postgres `users` table (`entity/User.java`): username, email, first/last name, roles. Has its own auto-increment `id`. | The Cognito user record (see below) — related by email/username, not a shared primary key. |
| Cognito user | An identity record in the AWS Cognito user pool `eu-west-1_SO2QlXsQe`, created via `AdminCreateUser` in `CognitoAuthServiceImpl`. Holds credentials and custom attributes (`custom:rl_role`, `custom:rl_group`, etc.). | The local `User` entity — Cognito is the source of truth for auth, Postgres for local profile/role data. |
| Invite | The flow triggered by `UserServiceImpl.createUser`: calls `AuthService.inviteUser` (Cognito `AdminCreateUser`, sends credentials by email) before saving the local `User` row. | Just "create" — creating a user always implies inviting them in Cognito first. |
| `AuthService` | The `service.cognito.AuthService` interface abstracting Cognito admin operations (invite/enable/disable/delete/update). Implemented by `CognitoAuthServiceImpl`. | The Spring Security concept "authentication service" — no Spring Security is configured in this repo. |
| Auditor | The value written to `created_by` / `last_modified_by` on entities extending `AbstractAuditingEntity`. Resolved from the `X-User-Id` request header (`SpringSecurityAuditorAware`), not from a security context. | A Spring Security `Authentication` principal — this repo has none configured. |
| Role (entity) | `entity/Role.java` — a local Postgres role linked to `User` via the `user_roles` join table. | Cognito's `custom:rl_role` attribute, which is a separate string value set via `updateRoles` and not backed by the `Role` entity. |
| `api-gateway` | A sibling service (image `ghcr.io/ngolik/api-gateway`) referenced in `docker-compose.yml`; presumed to front `auth-service`, but no gateway routing config lives in this repo. | Spring Cloud Gateway config — not present in `auth-service` itself. |
