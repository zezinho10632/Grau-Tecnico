---
status: completed
title: "Add common REST contracts"
type: backend
complexity: medium
dependencies:
  - task_01
---

# Task 3: Add common REST contracts

## Overview
Add shared API response foundations for validation errors, domain errors, request tracing, and pagination. This keeps all future controllers consistent and gives the frontend a stable contract.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST implement the standard error envelope described in the TechSpec.
- MUST map validation failures to a consistent 422 response.
- MUST map not-found, conflict, unauthorized, and forbidden cases consistently.
- MUST provide a reusable pagination response structure.
- SHOULD include requestId in error responses for diagnostics.
</requirements>

## Subtasks
- [x] 3.1 Create common error DTOs and domain exception types.
- [x] 3.2 Add global exception handling for validation and domain errors.
- [x] 3.3 Add reusable paginated response DTOs.
- [x] 3.4 Add request ID support for error responses.
- [x] 3.5 Ensure common contracts are independent from user, category, and drink domains.

## Implementation Details
Create small shared infrastructure under `common.error` and `common.pagination`. Reference the TechSpec sections "API Endpoints", "Error envelope", and "Pagination response".

### Relevant Files
- `src/main/kotlin/com/grau/tecnico/common/error/*` — New shared error handling package.
- `src/main/kotlin/com/grau/tecnico/common/pagination/*` — New shared pagination package.
- `src/test/kotlin/com/grau/tecnico/*` — Existing test tree for new controller/error tests.

### Dependent Files
- `src/main/kotlin/com/grau/tecnico/auth/*` — Auth errors will use shared error contracts.
- `src/main/kotlin/com/grau/tecnico/user/*` — User management errors will use shared contracts.
- `src/main/kotlin/com/grau/tecnico/category/*` — Category management errors will use shared contracts.
- `src/main/kotlin/com/grau/tecnico/drink/*` — Drink management and catalog errors will use shared contracts.

### Related ADRs
- [ADR-002: Versioned REST API Under /api/v1](adrs/adr-002.md) — Common contracts apply across all versioned endpoints.

## Deliverables
- Global REST error handling.
- Reusable paginated response model.
- Request ID included in error responses.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for common error response behavior **(REQUIRED)**

## Tests
- Unit tests:
  - [x] Domain not-found exception maps to the expected error code and message.
  - [x] Validation error details include field-level information.
  - [x] Pagination DTO reports page, size, totalItems, and totalPages correctly.
- Integration tests:
  - [x] Invalid JSON or validation failure returns the standard error envelope.
  - [x] Unknown resource cases return the standard error envelope with requestId.
- Test coverage target: >=80%
- All tests must pass

## Success Criteria
- All tests passing
- Test coverage >=80%
- Controllers added later can reuse common error and pagination contracts without duplication.
- Error responses are stable for future frontend consumption.
