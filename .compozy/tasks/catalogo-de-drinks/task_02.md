---
status: completed
title: "Create database schema and audit base"
type: backend
complexity: high
dependencies:
    - task_01
---

# Task 2: Create database schema and audit base

## Overview
Create the PostgreSQL schema required for users, roles, categories, and drinks. This task establishes Flyway migrations and timestamp auditing so later API tasks can focus on behavior instead of database setup.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST create Flyway migrations for users, roles, categories, drinks, and user-role relationships.
- MUST include timestamp audit columns for created and updated time.
- MUST support activation/deactivation fields for users, categories, and drinks.
- MUST store drink image bytes and image metadata in the `drinks` table.
- MUST add uniqueness and foreign-key constraints needed for domain integrity.
- SHOULD seed or otherwise make an initial ADMIN user possible for development and testing.
</requirements>

## Subtasks
- [ ] 2.1 Create initial Flyway migration for the approved schema.
- [ ] 2.2 Add audit base support for timestamp fields in JPA entities.
- [ ] 2.3 Add role representation compatible with ADMIN, EDITOR_DE_CATALOGO, and CLIENTE.
- [ ] 2.4 Add constraints for email uniqueness, category names, and drink-category relationships.
- [ ] 2.5 Ensure binary image columns are present on `drinks` but not needed for list projections.

## Implementation Details
Create database migrations and entity audit foundations. Reference the TechSpec sections "Data Models", "Development Sequencing", and "Technical Considerations" for required fields and constraints.

### Relevant Files
- `src/main/resources/db/migration/*` — New Flyway migrations will live here.
- `src/main/kotlin/com/grau/tecnico/common/audit/*` — New timestamp audit base should live here.
- `src/main/resources/application.properties` — Flyway and JPA behavior configured in the previous task.

### Dependent Files
- `src/main/kotlin/com/grau/tecnico/user/*` — User entities and repositories will map to this schema.
- `src/main/kotlin/com/grau/tecnico/category/*` — Category entities and repositories will map to this schema.
- `src/main/kotlin/com/grau/tecnico/drink/*` — Drink entities and repositories will map to this schema.

### Related ADRs
- [ADR-004: Store Drink Images In The Drink Table Via Multipart Upload](adrs/adr-004.md) — Requires image bytes and metadata inside the `drinks` table.
- [ADR-005: Flyway SQL Migrations](adrs/adr-005.md) — Requires SQL migrations as schema source of truth.

## Deliverables
- Flyway migration files for the MVP schema.
- JPA audit base or configuration for created/updated timestamps.
- Schema support for active/inactive records.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for Flyway migration execution **(REQUIRED)**

## Tests
- Unit tests:
  - [ ] Audit base defaults are compatible with entity creation and update timestamps.
  - [ ] Role enum or role mapping supports exactly ADMIN, EDITOR_DE_CATALOGO, and CLIENTE.
- Integration tests:
  - [ ] Flyway applies all migrations successfully against PostgreSQL Testcontainers.
  - [ ] Schema rejects duplicate user emails.
  - [ ] Schema stores and retrieves binary drink image data without truncation.
- Test coverage target: >=80%
- All tests must pass

## Success Criteria
- All tests passing
- Test coverage >=80%
- PostgreSQL schema matches the approved PRD and TechSpec data model.
- Later domain tasks can persist users, categories, drinks, roles, and image data.
