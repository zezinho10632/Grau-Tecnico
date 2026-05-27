# Workflow Memory

Keep only durable, cross-task context here. Do not duplicate facts that are obvious from the repository, PRD documents, or git history.

## Current State

## Shared Decisions

- Backend foundation now uses PostgreSQL/Testcontainers image `postgres:17.6-alpine` and Testcontainers BOM `1.21.3`; keep later integration tests aligned unless a real incompatibility appears.
- Password hashing is exposed through a shared Spring `PasswordEncoder` bean (`BCryptPasswordEncoder`) in `config.PasswordConfig`; auth should reuse this bean instead of defining a second encoder.
- Drink metadata responses expose image metadata but not `imageBytes`; list queries use `DrinkRepository.findAllRows` projection to avoid selecting the binary column.

## Shared Learnings

- Docker was unavailable during task_01 execution, so Testcontainers integration tests are committed but skipped locally with `disabledWithoutDocker = true`; run them in a Docker-enabled environment before relying on datasource/Flyway startup evidence.
- On this machine, `docker` is not installed (`docker ps` returns command not found), so Testcontainers evidence must be produced elsewhere or after installing Docker.
- Spring Boot 4 test slices use packages such as `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`; servlet security auto-config exclusions live under `org.springframework.boot.security.autoconfigure...`.
- Security filter beans used by full app configuration should avoid breaking sliced `@WebMvcTest` contexts; the JWT filter is conditional on `JwtTokenService` so common web/error tests can load without auth infrastructure.

## Open Risks

## Handoffs
