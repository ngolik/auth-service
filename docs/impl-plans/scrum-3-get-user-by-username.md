# Implementation Plan: Add GET /api/users/by-username/{username}

## Summary

- **Goal:** Add a `GET /api/users/by-username/{username}` endpoint returning the existing `UserDTO` shape; 200 when found, 404 when unknown.
- **In scope:** Controller handler, service method, tests for 200/404. Reuse existing `UserRepository.findByUsername` (already present) and existing `ResourceNotFoundException` → `GlobalExceptionHandler` 404 contract.
- **Out of scope:** Lookup by email, Cognito flow changes, auth/security on the endpoint, soft-delete/roles API, repository changes.
- **Architecture input:** `docs/architecture/scrum-3-get-user-by-username.md`

## Touch map

| Area | Why |
| --- | --- |
| `src/main/java/com/ngolik/authservice/service/UserService.java` | Add `getUserByUsername(String username)` to the interface |
| `src/main/java/com/ngolik/authservice/service/UserServiceImpl.java` | Implement it, mirroring `getUserById` |
| `src/main/java/com/ngolik/authservice/controller/UserController.java` | Add `GET /by-username/{username}` handler |
| `src/test/java/com/ngolik/authservice/controller/UserControllerTest.java` (new) | MockMvc test for 200 (found) and 404 (not found) |
| `src/test/java/com/ngolik/authservice/service/UserServiceImplTest.java` (new) | Unit test for `getUserByUsername` found/not-found branches |

No changes needed to `UserRepository`, `User` entity, `UserDTO`, or `GlobalExceptionHandler` — all already support this.

## Steps

### Step 1 — Service method

- **Outcome:** `UserService.getUserByUsername(String username)` returns a `UserDTO`, throwing `ResourceNotFoundException` when the username is unknown.
- **Approach:** Add the method signature to `UserService`. In `UserServiceImpl`, implement as `userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found with username " + username))`, then `userMapper.toDto(user)` — same shape as `getUserById`.
- **Tests:** `UserServiceImplTest` (new, Mockito-based, mirroring how `UserRepository`/`UserMapper` would be mocked) — one case returns a mapped `UserDTO` when the repository finds a user, one case asserts `ResourceNotFoundException` when the repository returns empty.
- **Done when:** Both cases pass; no other `UserServiceImpl` method changes.

### Step 2 — Controller endpoint

- **Outcome:** `GET /api/users/by-username/{username}` returns `200` with the `UserDTO` body when found, and `404` with the existing `GlobalExceptionHandler` error body when not found.
- **Approach:** Add `@GetMapping("/by-username/{username}")` handler to `UserController`, delegating to `userService.getUserByUsername(username)` and wrapping in `ResponseEntity.ok(...)` — same pattern as `getUserById`.
- **Tests:** `UserControllerTest` (new, `@WebMvcTest(UserController.class)` or MockMvc standalone with a mocked `UserService`) — one case asserts 200 + `UserDTO` JSON body when the service returns a user, one case asserts 404 when the service throws `ResourceNotFoundException`. Also assert existing `GET /api/users/{id}` and `GET /api/users` mappings are unaffected (no route ambiguity) as a quick regression check.
- **Done when:** Both cases pass; existing `/api/users` CRUD endpoints are unchanged (verified by reading the diff — no edits outside the new handler).

## Risks and mitigations

| Risk | Mitigation |
| --- | --- |
| Route ambiguity between `/api/users/{id}` (Long) and `/api/users/by-username/{username}` (String) | Different path segment counts — Spring MVC dispatches by pattern shape before type conversion, so no runtime clash. Confirmed via existing `@GetMapping("/{id}")` pattern in `UserController`. |
| This repo currently has zero active tests (`AuthServiceApplicationTests` is fully commented out) — no existing test conventions to follow | New test classes follow standard Spring Boot test annotations (`@WebMvcTest`, Mockito) since no prior pattern exists in-repo; flagged as a fresh convention, not an inferred one. |

## Open questions

- None blocking. `layout: spring-layers` from the brief is already satisfied — no new package layers introduced.
