# Task Memory: task_03.md

Keep only task-local execution context here. Do not duplicate facts that are obvious from the repository, task file, PRD documents, or git history.

## Objective Snapshot

- Add shared REST error and pagination contracts under `common.error` and `common.pagination` for future auth/user/category/drink controllers.

## Important Decisions

- Implemented request ID support as a highest-precedence `OncePerRequestFilter` using `X-Request-Id` when present, otherwise generating `req-<uuid>`.
- Domain errors are represented by a reusable `DomainException` base with typed 404/409/401/403 subclasses.
- Validation and malformed JSON map to HTTP 422 using the standard TechSpec envelope.

## Learnings

- Spring Framework 7 exposes method validation results through `HandlerMethodValidationException.parameterValidationResults`.
- `org.springframework.data.domain.Page<T>` in this setup requires `T : Any`, so `PaginatedResponse` uses the same bound.

## Files / Surfaces

- Added `src/main/kotlin/com/grau/tecnico/common/error/*` for DTOs, domain exceptions, request IDs, and global exception handling.
- Added `src/main/kotlin/com/grau/tecnico/common/pagination/PaginatedResponse.kt`.
- Added unit and MVC integration tests under `src/test/kotlin/com/grau/tecnico/common/*`.

## Errors / Corrections

- Initial compile failed due Spring Framework 7 API/package differences; corrected handler method validation access and Boot 4 test imports/security auto-config exclusions.
- Initial MVC test controller was nested and not registered by the WebMvc test slice; moved the test controller to top-level in the test file.

## Ready for Next Run

- `./gradlew check` passed after implementation, including `jacocoTestCoverageVerification`; Testcontainers tests remain skipped locally when Docker is unavailable.
