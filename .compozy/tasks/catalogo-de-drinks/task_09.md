---
status: completed
title: "Implement public catalog API and integration coverage"
type: backend
complexity: high
dependencies:
    - task_06
    - task_07
    - task_08
---

# Task 9: Implement public catalog API and integration coverage

## Overview
Implement the public catalog endpoints that future frontend clients will consume. This task completes the MVP by exposing active drink browsing, category filtering, detail retrieval, image access, and end-to-end integration coverage.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST expose public catalog routes under `/api/v1/catalog/drinks`.
- MUST list only active drinks whose categories are active.
- MUST support pagination and optional category filtering.
- MUST expose active drink detail without requiring JWT.
- MUST expose active drink image access without requiring JWT.
- MUST hide inactive drinks and drinks in inactive categories from public responses.
- MUST complete integration coverage for auth, admin/editor management, image handling, and public catalog behavior.
</requirements>

## Subtasks
- [ ] 9.1 Add public active drink list endpoint with pagination.
- [ ] 9.2 Add category filter support for public active drink lists.
- [ ] 9.3 Add public active drink detail endpoint.
- [ ] 9.4 Add public active drink image behavior and inactive-resource hiding.
- [ ] 9.5 Add end-to-end integration tests for MVP acceptance criteria.

## Implementation Details
Implement public catalog behavior either inside the drink module or a small catalog controller package, while keeping drink domain logic cohesive. Reference TechSpec sections "Public catalog", "Testing Approach", and "Development Sequencing".

### Relevant Files
- `src/main/kotlin/com/grau/tecnico/drink/*` — Drink data and active/public query behavior.
- `src/main/kotlin/com/grau/tecnico/category/*` — Category active status affects public visibility.
- `src/main/kotlin/com/grau/tecnico/config/*` — Public routes must remain unauthenticated.
- `src/main/kotlin/com/grau/tecnico/common/pagination/*` — Public list response uses shared pagination.

### Dependent Files
- `src/test/kotlin/com/grau/tecnico/*` — Integration test suite should cover the whole MVP flow.
- `src/main/resources/application.properties` — Test and runtime settings must support the final app behavior.

### Related ADRs
- [ADR-002: Versioned REST API Under /api/v1](adrs/adr-002.md) — Public catalog routes use API versioning.
- [ADR-004: Store Drink Images In The Drink Table Via Multipart Upload](adrs/adr-004.md) — Public list responses must not include image bytes.
- [ADR-006: Public Active Catalog Endpoints](adrs/adr-006.md) — Defines public active catalog access.
- [ADR-007: PostgreSQL Integration Tests With Testcontainers](adrs/adr-007.md) — Final acceptance requires PostgreSQL-backed integration tests.

## Deliverables
- Public active drink list endpoint.
- Public active drink detail endpoint.
- Public active drink image endpoint.
- Category filtering for active catalog results.
- MVP integration test coverage across core flows.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for public catalog and full MVP behavior **(REQUIRED)**

## Tests
- Unit tests:
  - [ ] Public list query excludes inactive drinks.
  - [ ] Public list query excludes drinks in inactive categories.
  - [ ] Category filter returns only drinks from the requested active category.
  - [ ] Public detail rejects inactive drink access as not found.
- Integration tests:
  - [ ] Public `GET /api/v1/catalog/drinks` works without JWT.
  - [ ] Public list returns paginated active drinks without image bytes.
  - [ ] Public detail returns description, price, ingredients, volume, alcohol content, and image reference/access.
  - [ ] Public image endpoint returns bytes for an active drink image.
  - [ ] Inactive drinks and inactive-category drinks are hidden from all public catalog endpoints.
  - [ ] End-to-end flow: admin login, create category, create drink, upload image, public catalog list/detail/image works.
- Test coverage target: >=80%
- All tests must pass

## Success Criteria
- All tests passing
- Test coverage >=80%
- MVP success criteria from the PRD are covered by automated tests.
- Backend is ready for the future frontend drink catalog phase.
