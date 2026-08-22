# Brief: Add GET /api/users/by-username/{username}

> Source: https://nikitagolik56.atlassian.net/browse/SCRUM-3 (Task)

## Tracker
- system: jira
- key: SCRUM-3
- type: Task
- url: https://nikitagolik56.atlassian.net/browse/SCRUM-3
- branch: feature/SCRUM-3-get-user-by-username
- commit_prefix: SCRUM-3

## Goal
Add a `GET /api/users/by-username/{username}` endpoint so integrations that only know a username (not the numeric id) can look up a user.

## In scope
- `GET /api/users/by-username/{username}`
- Return the existing `UserDTO` shape (same as get-by-id)
- HTTP 200 when found; HTTP 404 when unknown
- Controller + service (+ repository query if needed) + tests for 200/404

## Out of scope / non-goals
- Lookup by email
- Changing Cognito flows
- Auth / security on the endpoint
- Soft-delete / roles API

## Constraints
- Stay on the existing stack
- `layout:` `spring-layers`

## Unchanged contracts
- Existing `/api/users` CRUD behavior must not change

## Acceptance criteria
- [ ] `GET /api/users/by-username/{username}` returns 200 and the user when it exists
- [ ] Returns 404 when the username is unknown
- [ ] Existing `/api/users` CRUD behavior unchanged
- [ ] `./mvnw test` (or project test command) passes

## Suggested slug
`scrum-3-get-user-by-username`
