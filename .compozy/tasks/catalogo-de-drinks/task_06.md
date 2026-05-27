---
status: completed
title: "Implement category management API"
type: backend
complexity: high
dependencies:
  - task_02
  - task_03
  - task_05
---

# Task 6: Implement category management API

## Overview
Implement category management for administrators and catalog editors. Categories are product data, not hardcoded values, and they must support activation/deactivation without physical deletion.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST expose category admin endpoints under `/api/v1/admin/categories`.
- MUST allow ADMIN and EDITOR_DE_CATALOGO to create, list, update, activate, and deactivate categories.
- MUST reject unauthenticated users and CLIENTE role users for category management.
- MUST use activation/deactivation instead of physical delete.
- MUST return paginated category lists.
- SHOULD prevent invalid or duplicate category names according to schema/service rules.
</requirements>

## Subtasks
- [x] 6.1 Create category entity, repository, DTOs, and service.
- [x] 6.2 Add category create, list, detail, update, activate, and deactivate endpoints.
- [x] 6.3 Enforce role requirements for category management.
- [x] 6.4 Add validation and domain errors for invalid category operations.
- [x] 6.5 Add logs for category create/update/activate/deactivate actions.

## Implementation Details
Implement the category module under `com.grau.tecnico.category`. Reference TechSpec sections "Admin/editor categories", "Data Models", and "Monitoring and Observability".

### Relevant Files
- `src/main/kotlin/com/grau/tecnico/category/*` — New category domain package.
- `src/main/kotlin/com/grau/tecnico/config/*` — Security rules created by auth task.
- `src/main/kotlin/com/grau/tecnico/common/error/*` — Shared error handling.
- `src/main/kotlin/com/grau/tecnico/common/pagination/*` — Shared pagination response.

### Dependent Files
- `src/main/kotlin/com/grau/tecnico/drink/*` — Drinks depend on valid categories.
- `src/main/resources/db/migration/*` — Category schema was created by database task.

### Related ADRs
- [ADR-001: Modular Spring Boot Backend With Drink Domain Packages](adrs/adr-001.md) — Category module belongs in its own package.
- [ADR-006: Public Active Catalog Endpoints](adrs/adr-006.md) — Public catalog later depends on active categories.

## Deliverables
- Category entity, DTOs, repository, service, and controller.
- Category activation/deactivation behavior.
- Role-protected admin/editor category endpoints.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for category management endpoints **(REQUIRED)**

## Tests
- Unit tests:
- [x] Creating a category validates required fields.
- [x] Updating a category preserves id and audit fields.
- [x] Deactivating a category sets inactive state without deleting it.
- [x] Duplicate category name is rejected consistently.
- Integration tests:
- [x] ADMIN can create and list categories.
- [x] EDITOR_DE_CATALOGO can create and update categories.
- [x] CLIENTE cannot access admin category routes.
- [x] Deactivated category remains in admin list and is marked inactive.
- Test coverage target: >=80%
- All tests must pass

## Success Criteria
- All tests passing
- Test coverage >=80%
- Admin/editor category management meets the PRD scope.
- Drink tasks can depend on category lookup and active/inactive behavior.
