---
status: completed
title: "Implement user and role management"
type: backend
complexity: high
dependencies:
    - task_02
    - task_03
---

# Task 4: Implement user and role management

## Overview
Implement the administrator-managed user domain that supports authenticated access for the catalog backend. This task provides user persistence, password hashing, role assignment, and activation controls needed by authentication and authorization.

<critical>
- ALWAYS READ the PRD and TechSpec before starting
- REFERENCE TECHSPEC for implementation details — do not duplicate here
- FOCUS ON "WHAT" — describe what needs to be accomplished, not how
- MINIMIZE CODE — show code only to illustrate current structure or problem areas
- TESTS REQUIRED — every task MUST include tests in deliverables
</critical>

<requirements>
- MUST implement user entity/repository/service/controller for admin-managed users.
- MUST store passwords as one-way hashes, never plain text.
- MUST support ADMIN, EDITOR_DE_CATALOGO, and CLIENTE role assignment.
- MUST allow user listing, creation, detail retrieval, update, activation, and deactivation.
- MUST prevent non-admin access to user management endpoints once authorization is available.
- SHOULD avoid returning password hashes in any response.
</requirements>

## Subtasks
- [ ] 4.1 Create user domain model, DTOs, repository, and service.
- [ ] 4.2 Add password hashing support for user creation and password updates.
- [ ] 4.3 Add role assignment and role validation behavior.
- [ ] 4.4 Add admin user management endpoints under `/api/v1/admin/users`.
- [ ] 4.5 Add activation/deactivation behavior instead of physical deletion.

## Implementation Details
Implement the user module under `com.grau.tecnico.user`. Reference the TechSpec sections "Data Models", "Admin users", and "Development Sequencing" for endpoint and model requirements.

### Relevant Files
- `src/main/kotlin/com/grau/tecnico/user/*` — New user domain package.
- `src/main/kotlin/com/grau/tecnico/common/error/*` — Shared error responses for user validation and lookup failures.
- `src/main/resources/db/migration/*` — User and role schema created in the database task.

### Dependent Files
- `src/main/kotlin/com/grau/tecnico/auth/*` — Authentication will depend on active users and password hashes.
- `src/main/kotlin/com/grau/tecnico/config/*` — Security configuration will enforce admin-only access later.

### Related ADRs
- [ADR-001: Modular Spring Boot Backend With Drink Domain Packages](adrs/adr-001.md) — User module belongs in its own package.
- [ADR-003: Local JWT Authentication With HS256](adrs/adr-003.md) — Auth depends on local users and roles.

## Deliverables
- User domain entity, DTOs, repository, service, and controller.
- Password hashing for all stored passwords.
- Admin user management API contract.
- Unit tests with 80%+ coverage **(REQUIRED)**
- Integration tests for user persistence and management endpoints **(REQUIRED)**

## Tests
- Unit tests:
  - [ ] Creating a user hashes the password and never stores the raw password.
  - [ ] Duplicate email creation is rejected with a conflict-style domain error.
  - [ ] User activation and deactivation update visibility/state without deleting the record.
  - [ ] Responses never include passwordHash.
- Integration tests:
  - [ ] `POST /api/v1/admin/users` persists a valid user with roles.
  - [ ] `PATCH /api/v1/admin/users/{id}/deactivate` deactivates the user.
  - [ ] Listing users returns paginated user data without password hash fields.
- Test coverage target: >=80%
- All tests must pass

## Success Criteria
- All tests passing
- Test coverage >=80%
- User management supports the authentication and authorization tasks.
- Password and role data meet the PRD security requirements.
