---
status: completed
title: "Implement drink image upload and retrieval"
type: backend
complexity: high
dependencies:
  - task_07
---

# Task 8: Implement drink image upload and retrieval

## Overview
Implement multipart image upload for managed drinks and binary image retrieval for active catalog display. This task isolates binary handling from drink list endpoints to protect API performance and response size.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST expose `PUT /api/v1/admin/drinks/{id}/image` accepting multipart field `image`.
- MUST store image bytes and metadata in the `drinks` table.
- MUST expose image retrieval for active drinks through a dedicated endpoint.
- MUST return correct content type and binary response body for stored images.
- MUST reject image operations for unknown drinks with the standard error envelope.
- SHOULD validate empty files and missing multipart parts.
</requirements>

## Subtasks
- [x] 8.1 Add multipart upload handling for managed drink images.
- [x] 8.2 Persist image bytes, content type, original filename, and size in the drink record.
- [x] 8.3 Add dedicated image retrieval response behavior.
- [x] 8.4 Ensure binary data remains excluded from all list responses.
- [x] 8.5 Add logs for image upload actions.

## Implementation Details
Extend the drink module with image-specific service and controller behavior. Reference TechSpec sections "Drink Image Handling", "Admin/editor drinks", "Public catalog", and "Known Risks".

### Relevant Files
- `src/main/kotlin/com/grau/tecnico/drink/*` — Existing drink module from task 07.
- `src/main/resources/db/migration/*` — Drink image columns created by task 02.
- `src/main/kotlin/com/grau/tecnico/common/error/*` — Standard image validation and lookup errors.

### Dependent Files
- `src/main/kotlin/com/grau/tecnico/drink/*Catalog*` — Public catalog detail and image behavior in task 09 depends on image retrieval.
- `src/test/kotlin/com/grau/tecnico/drink/*` — Existing drink tests should expand for binary behavior.

### Related ADRs
- [ADR-004: Store Drink Images In The Drink Table Via Multipart Upload](adrs/adr-004.md) — Defines multipart upload and storage inside `drinks`.
- [ADR-007: PostgreSQL Integration Tests With Testcontainers](adrs/adr-007.md) — Binary persistence must be verified against PostgreSQL.

## Deliverables
- Multipart image upload endpoint.
- Dedicated image retrieval endpoint behavior.
- Binary and metadata persistence in drink records.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for multipart upload and image retrieval **(REQUIRED)**

## Tests
- Unit tests:
  - [x] Empty image upload is rejected with validation error.
  - [x] Image metadata is captured from multipart upload.
  - [x] Unknown drink image upload is rejected as not found.
  - [x] Image retrieval response includes stored content type.
- Integration tests:
  - [x] `PUT /api/v1/admin/drinks/{id}/image` stores bytes and metadata in PostgreSQL.
  - [x] Image retrieval returns the same bytes uploaded.
  - [x] Image retrieval for an unknown drink returns the standard error envelope.
  - [x] Drink list response still omits image bytes after image upload.
- Test coverage target: >=80%
- All tests must pass

## Success Criteria
- All tests passing
- Test coverage >=80%
- Future frontend can retrieve images through dedicated endpoints.
- Binary handling does not pollute list responses.
