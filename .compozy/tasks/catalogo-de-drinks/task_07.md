---
status: completed
title: "Implement drink management API"
type: backend
complexity: high
dependencies:
  - task_02
  - task_03
  - task_05
  - task_06
---

# Task 7: Implement drink management API

## Overview
Implement the protected drink management API for administrators and catalog editors. This task covers drink metadata and lifecycle behavior while leaving image binary upload/retrieval to the dedicated image task.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST expose drink admin endpoints under `/api/v1/admin/drinks` except image upload.
- MUST support create, list, detail, update, activate, and deactivate for drinks.
- MUST include name, description, price, category, active status, volume ml, ingredients, and alcohol content.
- MUST validate that referenced categories exist and are usable for drink creation/update.
- MUST ensure list responses do not include image binary data.
- MUST allow ADMIN and EDITOR_DE_CATALOGO and reject CLIENTE for management routes.
</requirements>

## Subtasks
- [x] 7.1 Create drink entity, repository, DTOs, and service for metadata management.
- [x] 7.2 Add drink create, list, detail, update, activate, and deactivate endpoints.
- [x] 7.3 Enforce category relationship validation.
- [x] 7.4 Ensure admin list responses exclude image bytes.
- [x] 7.5 Add logs for drink create/update/activate/deactivate actions.

## Implementation Details
Implement drink metadata management under `com.grau.tecnico.drink`. Reference TechSpec sections "Admin/editor drinks", "Data Models", and "Known Risks".

### Relevant Files
- `src/main/kotlin/com/grau/tecnico/drink/*` — New drink domain package.
- `src/main/kotlin/com/grau/tecnico/category/*` — Category lookup and validation dependency.
- `src/main/kotlin/com/grau/tecnico/common/error/*` — Shared error handling.
- `src/main/kotlin/com/grau/tecnico/common/pagination/*` — Shared pagination response.

### Dependent Files
- `src/main/kotlin/com/grau/tecnico/drink/*Image*` — Image endpoints will extend this module in task 08.
- `src/main/kotlin/com/grau/tecnico/catalog/*` or `src/main/kotlin/com/grau/tecnico/drink/*Catalog*` — Public catalog routes will depend on active drink behavior in task 09.

### Related ADRs
- [ADR-001: Modular Spring Boot Backend With Drink Domain Packages](adrs/adr-001.md) — Drink module uses domain-specific naming.
- [ADR-004: Store Drink Images In The Drink Table Via Multipart Upload](adrs/adr-004.md) — Drink lists must avoid image bytes.
- [ADR-006: Public Active Catalog Endpoints](adrs/adr-006.md) — Public catalog later exposes active drinks only.

## Deliverables
- Drink metadata entity, DTOs, repository, service, and controller.
- Protected admin/editor drink management endpoints.
- List projections or DTO mapping that excludes binary image payloads.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for drink management endpoints **(REQUIRED)**

## Tests
- Unit tests:
  - [x] Creating a drink validates required name, price, category, volume, ingredients, and alcohol content fields.
  - [x] Creating a drink with an unknown category is rejected.
  - [x] Deactivating a drink sets inactive state without deleting it.
  - [x] Drink list DTOs do not expose imageBytes.
- Integration tests:
  - [x] ADMIN can create and list drinks.
  - [x] EDITOR_DE_CATALOGO can update drinks.
  - [x] CLIENTE cannot access admin drink routes.
  - [x] Drink list response omits binary image data even when a drink has image bytes in the database.
- Test coverage target: >=80%
- All tests must pass

## Success Criteria
- All tests passing
- Test coverage >=80%
- Admin/editor drink management meets the PRD scope.
- Drink list responses remain lightweight and safe for future frontend use.
