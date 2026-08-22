# Architecture: Add GET /api/users/by-username/{username}

## 1. Scope and constraints

- **Problem**: Integrations that only know a user's username (not the numeric id) have no way to look the user up; only `GET /api/users/{id}` exists today.
- **Goals**: Add `GET /api/users/by-username/{username}` returning the existing `UserDTO` shape; 200 when found, 404 when unknown.
- **Non-goals**: Lookup by email, changes to Cognito flows, auth/security on the endpoint, soft-delete/roles API.
- **Constraints**: `layout: spring-layers`; stay on existing stack; existing `/api/users` CRUD behavior must not change.
- **Sources used**: `docs/briefs/scrum-3-get-user-by-username.md`; code — `controller/UserController.java`, `controller/GlobalExceptionHandler.java`, `service/UserService.java`, `service/UserServiceImpl.java`, `repository/UserRepository.java`, `dto/UserDTO.java`.

## 2. Existing shape to respect

- `UserController` (REST layer) delegates all logic to `UserService`; it does no lookup itself.
- `GlobalExceptionHandler` already maps `ResourceNotFoundException` → HTTP 404 with a `{"message": ...}` body — this is the existing not-found contract, used by `getUserById`.
- `UserRepository` **already exposes** `Optional<User> findByUsername(String username)` — no repository change is needed.
- `UserServiceImpl.getUserById` establishes the pattern to mirror: `repository.find...().orElseThrow(() -> new ResourceNotFoundException(...))`, then `userMapper.toDto(user)`.
- No authentication/authorization layer exists anywhere in this repo (confirmed in `ARCHITECTURE.md`) — the new endpoint stays unauthenticated, consistent with the rest of `/api/users` and the brief's explicit non-goal.

## 3. Recommended change

Single recommendation — the existing controller/service/repository pattern dictates the shape; no real trade-off exists.

| Component | Responsibility | Notes |
| --- | --- | --- |
| `UserController` | New handler `GET /by-username/{username}` under `/api/users`, delegates to `UserService`, wraps result in `ResponseEntity.ok(...)` | Two-segment path (`/by-username/{username}`) does not collide with the existing single-segment `/{id}` mapping |
| `UserService` / `UserServiceImpl` | New method `getUserByUsername(String username)`: `userRepository.findByUsername(...).orElseThrow(ResourceNotFoundException)`, map to `UserDTO` | Mirrors `getUserById` exactly |
| `UserRepository` | No change | `findByUsername` already exists |

- **Happy path**: controller → service → `UserRepository.findByUsername` → `UserMapper.toDto` → 200 with `UserDTO`.
- **Failure path**: username not found → `ResourceNotFoundException` → existing `GlobalExceptionHandler` → 404 JSON, same contract as `getUserById`.
- **Data classes**: reuses existing `UserDTO` (public) and `User` entity (internal) — no new fields, no sensitive-data change.
- **Authn/authz**: none — matches current `/api/users` endpoints and the brief's non-goal.

## 4. Key decisions and risks

| Decision | Options considered | Choice | Rationale |
| --- | --- | --- | --- |
| Route shape | `/api/users/by-username/{username}` vs query param `/api/users?username=` | `/api/users/by-username/{username}` | Matches the brief's explicit path; avoids ambiguity with the existing collection `GET` |
| Repository query | Add a new derived query vs reuse existing one | Reuse `UserRepository.findByUsername` | Already present in the codebase; avoids duplicating a JPA derived query |
| Not-found handling | New exception type vs reuse existing one | Reuse `ResourceNotFoundException` | `GlobalExceptionHandler` already maps it to 404 — keeps behavior identical to `getUserById` |

No open questions blocking implementation. This is an additive, low-risk change that reuses established patterns end to end.

## 5. Implementation handoff

Implementation plan should cover:
- `controller/UserController.java` — new endpoint handler
- `service/UserService.java` — new interface method
- `service/UserServiceImpl.java` — implementation mirroring `getUserById`
- Tests: controller/service-level test(s) covering the 200 (found) and 404 (not found) paths, per the brief's acceptance criteria

No repository or entity changes needed — `findByUsername` already exists on `UserRepository`.

Branch: `feature/SCRUM-3-get-user-by-username` (already checked out, per Tracker).
