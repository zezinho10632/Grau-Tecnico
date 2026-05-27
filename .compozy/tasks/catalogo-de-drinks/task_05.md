---
status: completed
title: "Implement JWT authentication and authorization"
type: backend
complexity: high
dependencies:
  - task_03
  - task_04
---

# Task 5: Implement JWT authentication and authorization

## Overview
Implement email/password login, JWT issuing, JWT parsing, and role-based route protection. This task turns user management into an authenticated backend suitable for admin and editor operations.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST expose `POST /api/v1/auth/login` for email/password authentication.
- MUST issue JWT tokens using configurable HS256 secret and expiration.
- MUST reject invalid credentials and inactive users.
- MUST enforce ADMIN-only access for user management endpoints.
- MUST enforce ADMIN or EDITOR_DE_CATALOGO access for category and drink admin endpoints once those endpoints exist.
- MUST keep public catalog endpoints unauthenticated.
</requirements>

## Subtasks
- [x] 5.1 Add JWT token service and authenticated principal model.
- [x] 5.2 Add login request/response DTOs and auth controller.
- [x] 5.3 Add Spring Security filter/configuration for Bearer JWT authentication.
- [x] 5.4 Add role-based authorization rules for admin, editor, and public route groups.
- [x] 5.5 Add logs for successful login, failed login, and unauthorized access attempts.

## Implementation Details
Implement the auth module under `com.grau.tecnico.auth` and security configuration under `com.grau.tecnico.config`. Reference TechSpec sections "Core Interfaces", "Auth", and "Monitoring and Observability".

### Relevant Files
- `src/main/kotlin/com/grau/tecnico/auth/*` — New authentication module.
- `src/main/kotlin/com/grau/tecnico/config/*` — New Spring Security and JWT configuration.
- `src/main/kotlin/com/grau/tecnico/user/*` — User lookup, password hashes, active status, and roles are required.
- `src/main/kotlin/com/grau/tecnico/common/error/*` — Shared 401/403/error behavior.

### Dependent Files
- `src/main/kotlin/com/grau/tecnico/category/*` — Category admin endpoints will rely on role enforcement.
- `src/main/kotlin/com/grau/tecnico/drink/*` — Drink admin endpoints will rely on role enforcement.

### Related ADRs
- [ADR-002: Versioned REST API Under /api/v1](adrs/adr-002.md) — Login route lives under versioned API.
- [ADR-003: Local JWT Authentication With HS256](adrs/adr-003.md) — Defines the local JWT strategy.
- [ADR-006: Public Active Catalog Endpoints](adrs/adr-006.md) — Public catalog routes remain unauthenticated.

## Deliverables
- Login endpoint and JWT token service.
- Security filter and route authorization rules.
- Standard 401 and 403 behavior.
- Authentication/authorization logs.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for login and protected route access **(REQUIRED)**

## Tests
- Unit tests:
  - [x] Valid active user credentials produce a token response.
  - [x] Invalid password is rejected without issuing a token.
  - [x] Inactive user is rejected without issuing a token.
  - [x] Token parsing returns user id, email, and roles.
- Integration tests:
  - [x] `POST /api/v1/auth/login` returns 200 with a Bearer token for valid credentials.
  - [x] Invalid credentials return 401 using the standard error envelope.
  - [x] User management endpoint rejects unauthenticated requests.
  - [x] User management endpoint rejects EDITOR_DE_CATALOGO access.
- Test coverage target: >=80%
- All tests must pass

## Success Criteria
- All tests passing
- Test coverage >=80%
- JWT auth works end-to-end with local users.
- Role boundaries match the PRD for admin, editor, and client/public access.
