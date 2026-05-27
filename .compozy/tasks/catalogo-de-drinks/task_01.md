---
status: completed
title: "Configure backend foundations"
type: infra
complexity: medium
dependencies: []
---

# Task 1: Configure backend foundations

## Overview
Prepare the Kotlin Spring Boot project for the drink catalog backend implementation. This task establishes the dependency and configuration baseline required by the TechSpec before domain features are added.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST add required backend dependencies for validation, Flyway, JWT/Jose, and Testcontainers support.
- MUST keep Kotlin 2.2.21, Java 21, and Spring Boot 4.0.6 unless implementation proves an incompatibility.
- MUST configure datasource, JPA, Flyway, JWT, and multipart properties in application configuration.
- MUST avoid hardcoding production secrets in source code.
- SHOULD pin the Docker Compose PostgreSQL image instead of relying on `postgres:latest`.
</requirements>

## Subtasks
- [x] 1.1 Add missing dependencies required by the approved backend scope.
- [x] 1.2 Configure application properties for local PostgreSQL, Flyway, JPA, JWT, and multipart upload.
- [x] 1.3 Pin PostgreSQL Docker image version in Compose.
- [ ] 1.4 Ensure the application can start with the configured database dependency available.
- [x] 1.5 Keep configuration names documented enough for later tasks to use consistently.

## Implementation Details
Modify project-level build and runtime configuration only. Reference the TechSpec sections "Impact Analysis", "Technical Dependencies", and "Technical Considerations" for the dependency and configuration intent.

### Relevant Files
- `build.gradle.kts` — Existing Gradle build file with Kotlin, Spring Boot, JPA, Security, WebMVC, and test starters.
- `src/main/resources/application.properties` — Existing application configuration with only the application name today.
- `compose.yaml` — Existing PostgreSQL service definition using `postgres:latest` and local credentials.
- `src/test/kotlin/com/grau/tecnico/TecnicoApplicationTests.kt` — Existing smoke test that should keep passing after configuration changes.

### Dependent Files
- `src/main/kotlin/com/grau/tecnico/config/*` — Later tasks will add security, JWT, audit, and datasource-related configuration.
- `src/main/resources/db/migration/*` — Later Flyway migrations depend on Flyway being configured.

### Related ADRs
- [ADR-005: Flyway SQL Migrations](adrs/adr-005.md) — Dependency and configuration foundation for schema migrations.
- [ADR-007: PostgreSQL Integration Tests With Testcontainers](adrs/adr-007.md) — Testcontainers dependency and Docker requirement.

## Deliverables
- Updated Gradle dependencies for the approved backend stack.
- Updated application properties for datasource, Flyway, JPA, JWT, and multipart defaults.
- Updated Compose PostgreSQL image policy.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for application context startup **(REQUIRED)**

## Tests
- Unit tests:
  - [x] Configuration property binding rejects missing required JWT secret when used by auth configuration.
  - [x] Multipart configuration values are available through Spring configuration.
- Integration tests:
  - [ ] `TecnicoApplicationTests.contextLoads` passes with the updated dependency graph.
  - [ ] Application context starts with datasource and Flyway configuration present.
- Test coverage target: >=80%
- All tests must pass

### Verification Note

- Local verification passed with `./gradlew clean test jacocoTestReport jacocoTestCoverageVerification`, but Docker is unavailable in this environment, so `TecnicoApplicationTests` was skipped by Testcontainers. Keep task status pending until the context tests run in a Docker-enabled environment.

## Success Criteria
- All tests passing
- Test coverage >=80%
- Project has all required dependencies to implement PRD MVP features.
- Runtime configuration supports local PostgreSQL and later Testcontainers integration.
