# auth-service AI context

Durable, repo-specific context for AI-assisted delivery. Read this set
**before** writing code so you don't have to rediscover the codebase per
feature. See `references/doc-first-context.md` in the engineering playbook
plugin for the token-discipline read order (G0-G4).

## Index

| Doc | Status | Owner |
| --- | --- | --- |
| [system-overview.md](system-overview.md) | drafted from code | |
| [constraints.md](constraints.md) | drafted from code | |
| [glossary.md](glossary.md) | drafted from code | |
| [structure.md](structure.md) | drafted from code | |
| [delivery-log.md](delivery-log.md) | empty table, ready to fill | |

## Known gaps

- [ ] No active tests exist (`AuthServiceApplicationTests` is fully commented out).
- [ ] No authentication/authorization is implemented despite `jjwt-*`
      dependencies being present — confirm with the team whether this is
      planned before building features that assume a security context.
- [ ] `api-gateway` routing/fronting behavior is inferred from
      `docker-compose.yml` only, not verified against that repo's code.
- [ ] No `docs/briefs/`, `docs/architecture/`, or `docs/impl-plans/`
      directories exist yet — they will be created as features are delivered.

## Next feature

Start the next feature with:

```text
/demo-engineering:feature-delivery-playbook docs/briefs/<slug>.md
```

Write the brief first (`docs/briefs/<slug>.md`), include `layout: spring-layers`
per `constraints.md`, then hand off to the playbook above.
