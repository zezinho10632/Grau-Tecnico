# Task Memory: task_02.md

Keep only task-local execution context here. Do not duplicate facts that are obvious from the repository, task file, PRD documents, or git history.

## Objective Snapshot

- Create the initial PostgreSQL/Flyway schema for users, roles, user-role links, categories, drinks, image binary metadata, active flags, and timestamp auditing.
- Add minimal JPA audit base and role representation needed by later user/category/drink tasks.

## Important Decisions

- Used a single initial migration `V1__create_catalog_schema.sql` because this task establishes the MVP schema from an empty database.
- Added case-insensitive unique indexes for user email and category name to protect domain integrity beyond exact-case duplicates.
- Seeded roles and a development ADMIN user (`admin@example.com`) in the initial migration so later auth/user tasks have a bootstrap path.

## Learnings

- Local unit tests and coverage pass, but Testcontainers integration tests are skipped because Docker is not installed on this machine.

## Files / Surfaces

- Added `src/main/resources/db/migration/V1__create_catalog_schema.sql`.
- Added `src/main/kotlin/com/grau/tecnico/common/audit/AuditableEntity.kt`.
- Added `src/main/kotlin/com/grau/tecnico/config/JpaAuditConfig.kt`.
- Added `src/main/kotlin/com/grau/tecnico/user/RoleName.kt`.
- Added unit tests for audit callbacks and exact role names.
- Added PostgreSQL Testcontainers schema integration tests for Flyway, duplicate emails, and image bytes.

## Errors / Corrections

- `AGENTS.md` and project-local `CLAUDE.md` are absent in the project directory; used session-loaded global `CLAUDE.md` instructions.
- `docker ps` failed with `docker: comando não encontrado`, so completion tracking cannot honestly be marked complete until integration tests run in a Docker-enabled environment.

## Ready for Next Run

- Run `./gradlew test --rerun-tasks` after Docker is installed or in CI to execute the skipped Testcontainers tests.
- If Testcontainers passes, update task_02 and `_tasks.md` tracking to completed; automatic commits are disabled for this run.
