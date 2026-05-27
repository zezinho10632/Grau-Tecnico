# Catálogo de Drinks - Technical Specification

## Executive Summary

The backend will be implemented as a modular Kotlin Spring Boot API under `/api/v1`, using PostgreSQL, Spring Security, Spring Data JPA, Flyway migrations, and Testcontainers integration tests. The design follows the approved drink catalog domain structure: auth, user, category, drink, config, and small shared infrastructure for REST errors and pagination.

The primary trade-off is storing drink images directly in the `drinks` table as binary data. This matches the product decision, but requires strict DTO/projection design so list endpoints never load or return binary payloads.

## System Architecture

### Component Overview

- `config`: Spring Security, JWT, CORS, JPA auditing, datasource, Flyway, and application-level configuration.
- `auth`: Login endpoint, password validation, JWT issuing, authenticated principal resolution.
- `user`: Admin-managed users, roles, activation/deactivation, password hashing.
- `category`: Admin/editor-managed drink categories with activation/deactivation.
- `drink`: Admin/editor drink CRUD, public catalog reads, multipart image upload, image retrieval.
- `common.error`: Global REST error envelope and exception mapping.
- `common.pagination`: Shared paginated response DTOs.
- `common.audit`: Timestamp auditing fields for entities.

Data flow:

- Admin/editor logs in through `auth`.
- JWT is sent as `Authorization: Bearer <token>`.
- Protected admin routes validate JWT and role permissions.
- Public catalog routes expose only active categories and active drinks.
- Drink lists return metadata only; image binary is only returned by image/detail-specific endpoints.
- Flyway owns schema creation and migration.

## Implementation Design

### Core Interfaces

```kotlin
interface JwtTokenService {
    fun issueToken(user: AuthenticatedUser): TokenResponse
    fun parseToken(token: String): AuthenticatedUser
}

data class AuthenticatedUser(
    val id: UUID,
    val email: String,
    val roles: Set<RoleName>,
)
```

```kotlin
interface DrinkCatalogService {
    fun listActiveDrinks(categoryId: UUID?, pageable: Pageable): Page<DrinkSummaryResponse>
    fun getActiveDrink(id: UUID): DrinkDetailResponse
    fun getActiveDrinkImage(id: UUID): DrinkImageResponse
}
```

### Data Models

Core entities:

- `User`: id, name, email, passwordHash, roles, active, createdAt, updatedAt.
- `Category`: id, name, description, active, createdAt, updatedAt.
- `Drink`: id, name, description, price, category, active, volumeMl, ingredients, alcoholContent, imageBytes, imageContentType, imageOriginalName, imageSizeBytes, createdAt, updatedAt.
- `RoleName`: ADMIN, EDITOR_DE_CATALOGO, CLIENTE.

Important modeling rules:

- `Drink.imageBytes` must never be included in list DTOs.
- `Drink.price` uses `BigDecimal`.
- `Drink.ingredients` can start as text for MVP simplicity.
- `Drink.alcoholContent` can use decimal percentage.
- `Category` and `Drink` use activation/deactivation instead of physical delete.
- User deletion is also represented as deactivation.

### API Endpoints

Auth:

- `POST /api/v1/auth/login`
- Request: `{ "email": "admin@example.com", "password": "secret" }`
- Response 200: `{ "accessToken": "...", "tokenType": "Bearer", "expiresIn": 3600 }`
- Errors: 401 invalid credentials, 422 validation failed.

Admin users:

- `GET /api/v1/admin/users`
- `POST /api/v1/admin/users`
- `GET /api/v1/admin/users/{id}`
- `PATCH /api/v1/admin/users/{id}`
- `PATCH /api/v1/admin/users/{id}/activate`
- `PATCH /api/v1/admin/users/{id}/deactivate`
- Auth: ADMIN only.

Admin/editor categories:

- `GET /api/v1/admin/categories`
- `POST /api/v1/admin/categories`
- `GET /api/v1/admin/categories/{id}`
- `PATCH /api/v1/admin/categories/{id}`
- `PATCH /api/v1/admin/categories/{id}/activate`
- `PATCH /api/v1/admin/categories/{id}/deactivate`
- Auth: ADMIN or EDITOR_DE_CATALOGO.

Admin/editor drinks:

- `GET /api/v1/admin/drinks`
- `POST /api/v1/admin/drinks`
- `GET /api/v1/admin/drinks/{id}`
- `PATCH /api/v1/admin/drinks/{id}`
- `PATCH /api/v1/admin/drinks/{id}/activate`
- `PATCH /api/v1/admin/drinks/{id}/deactivate`
- `PUT /api/v1/admin/drinks/{id}/image`
- Image request: `multipart/form-data` with file field `image`.
- Auth: ADMIN or EDITOR_DE_CATALOGO.

Public catalog:

- `GET /api/v1/catalog/drinks?page=0&size=20&categoryId=<uuid>`
- `GET /api/v1/catalog/drinks/{id}`
- `GET /api/v1/catalog/drinks/{id}/image`
- Public access.
- Only active drinks and active categories are returned.

Error envelope:

```json
{
  "error": {
    "code": "drink_not_found",
    "message": "Drink not found",
    "details": {},
    "requestId": "req-..."
  }
}
```

Pagination response:

```json
{
  "items": [],
  "page": 0,
  "size": 20,
  "totalItems": 100,
  "totalPages": 5
}
```

## Integration Points

No external production services are required in MVP.

Local development integration:

- PostgreSQL through Docker Compose.
- Test PostgreSQL through Testcontainers.

Future integration points deliberately out of scope:

- Cloudinary/S3 image storage.
- Frontend application.
- Payment/order systems.

## Impact Analysis

| Component | Impact Type | Description and Risk | Required Action |
|-----------|-------------|----------------------|-----------------|
| build.gradle.kts | modified | Add Flyway, validation, JWT/Jose, Testcontainers dependencies | Update Gradle dependencies |
| application.properties | modified | Add datasource, JPA, Flyway, JWT, logging settings | Define dev/test properties |
| config | new | Security, JWT, CORS, JPA auditing | Create configuration classes |
| auth | new | Login and JWT issuing | Implement controller/service/security |
| user | new | Admin-managed users and roles | Implement entity, repository, service, controller |
| category | new | Drink category management | Implement CRUD and active filtering |
| drink | new | Drink CRUD, image upload, catalog reads | Implement entity, repository, service, controllers |
| common.error | new | Standard REST errors | Implement exception handler |
| migrations | new | Database schema control | Add Flyway SQL scripts |
| tests | modified/new | Integration coverage with PostgreSQL | Add Testcontainers setup |

## Testing Approach

### Unit Tests

- Auth password validation and token issuing.
- Role permission decisions.
- Category validation rules.
- Drink validation rules.
- Active/inactive visibility rules.
- Error mapping for domain exceptions.

### Integration Tests

- Flyway migrations apply cleanly against PostgreSQL.
- Login returns JWT for valid active users.
- Invalid credentials return 401.
- ADMIN can manage users.
- EDITOR_DE_CATALOGO cannot manage users.
- ADMIN and EDITOR_DE_CATALOGO can manage categories and drinks.
- Public catalog lists only active drinks.
- Category filter returns only active drinks from the selected category.
- Drink list responses do not include image binary data.
- Multipart image upload stores binary content in PostgreSQL.
- Image endpoint returns correct content type and bytes.
- Inactive drink image/detail is not exposed publicly.

## Development Sequencing

### Build Order

1. Add dependencies and configuration foundations - no dependencies.
2. Add Flyway initial schema - depends on step 1.
3. Add common REST error and pagination contracts - depends on step 1.
4. Add user entity, roles, repository, and password hashing - depends on steps 1 and 2.
5. Add JWT auth and Spring Security configuration - depends on steps 3 and 4.
6. Add category entity, repository, service, and admin/editor endpoints - depends on steps 2, 3, and 5.
7. Add drink entity with image binary fields, repository, service, and admin/editor endpoints - depends on steps 2, 3, 5, and 6.
8. Add multipart image upload and image retrieval endpoints - depends on step 7.
9. Add public catalog endpoints - depends on steps 6, 7, and 8.
10. Add timestamp auditing and finalize entity audit fields - depends on steps 4, 6, and 7.
11. Add integration tests with Testcontainers - depends on steps 2 through 10.
12. Add API documentation notes or OpenAPI configuration if selected later - depends on stable endpoints.

### Technical Dependencies

- Docker must be available for Testcontainers.
- PostgreSQL remains the target database.
- JWT secret must be configurable and not hardcoded for production.
- Image size limit remains undefined and should be revisited before production hardening.

## Monitoring and Observability

Log events:

- Successful login.
- Failed login.
- User created/updated/deactivated.
- Category created/updated/activated/deactivated.
- Drink created/updated/activated/deactivated.
- Drink image uploaded.
- Unauthorized access attempt.
- Validation failure summary.

Structured fields:

- requestId
- userId when authenticated
- role list
- resourceType
- resourceId
- action
- status

No metrics or alerting are required in MVP, but logs should make operational debugging possible.

## Technical Considerations

### Key Decisions

- Use `/api/v1` path versioning because the API will feed a future frontend.
- Use public catalog endpoints because drink browsing should not require login.
- Use HS256 JWT because this is a single backend service.
- Use Flyway because schema changes must be repeatable and controlled.
- Store image binary in the `drinks` table because the user explicitly chose it.
- Use Testcontainers because PostgreSQL behavior matters for migrations, JPA, and binary image storage.

### Known Risks

- Binary image storage in `drinks` can slow queries if entity loading is careless.
- No image size limit can create large database rows.
- Public image endpoints may need rate limiting later.
- `postgres:latest` in Docker Compose can change behavior unexpectedly.
- Spring Boot 4 is recent, so dependency choices should be verified during implementation.

Mitigations:

- Use DTO projections or repository queries that exclude binary fields in list responses.
- Keep image binary access isolated to dedicated endpoints.
- Pin PostgreSQL image version in Compose during implementation.
- Add Testcontainers integration tests early.
- Keep security configuration explicit before adding controllers.

## Architecture Decision Records

- [ADR-001: Modular Spring Boot Backend With Drink Domain Packages](adrs/adr-001.md) — Use a modular monolith with drink-focused domain packages.
- [ADR-002: Versioned REST API Under /api/v1](adrs/adr-002.md) — Version all REST endpoints under `/api/v1`.
- [ADR-003: Local JWT Authentication With HS256](adrs/adr-003.md) — Use local HS256 JWT authentication for the first backend.
- [ADR-004: Store Drink Images In The Drink Table Via Multipart Upload](adrs/adr-004.md) — Accept multipart uploads and persist image bytes in the drinks table.
- [ADR-005: Flyway SQL Migrations](adrs/adr-005.md) — Use Flyway SQL migrations for PostgreSQL schema control.
- [ADR-006: Public Active Catalog Endpoints](adrs/adr-006.md) — Public catalog endpoints expose only active drink data.
- [ADR-007: PostgreSQL Integration Tests With Testcontainers](adrs/adr-007.md) — Use PostgreSQL Testcontainers for integration tests.
