# Catálogo de Drinks - Product Requirements Document

## Overview

Catálogo de Drinks is a backend API product for managing and exposing a drink catalog. The system allows authenticated administrative users to manage drinks, drink categories, catalog users, and drink images, while client users can browse active drinks through public catalog endpoints.

The product solves the need for a structured backend foundation for a future frontend drink menu experience. It focuses on drink discovery, category organization, price visibility, and image-centered presentation, while keeping the first delivery limited to backend capabilities.

## Goals

- Provide a backend API for a drink catalog with authentication and role-based access.
- Allow catalog administrators and catalog editors to manage drink categories and drinks.
- Allow administrators to manage users and access roles.
- Allow client users and future frontend consumers to list active drinks, filter by category, and view drink details.
- Store drink image content in the system persistence layer so the future frontend can display drink images.
- Keep list responses paginated and lightweight, avoiding large binary image payloads in catalog lists.
- Establish production-initial quality: validation, standardized REST errors, audit trail, logs, and tests.

## User Stories

### Client

- As a client, I want to list active drinks so that I can browse available drink options.
- As a client, I want to filter drinks by category so that I can quickly find the kind of drink I want.
- As a client, I want to view a drink detail page so that I can see its description, price, ingredients, volume, alcohol content, and image.
- As a client, I want inactive drinks to be hidden so that I only see drinks currently available in the catalog.

### Catalog Editor

- As a catalog editor, I want to create and update drink categories so that the catalog stays organized.
- As a catalog editor, I want to create and update drinks so that the menu reflects the current offering.
- As a catalog editor, I want to upload or update drink images so that drinks can be visually presented in the future frontend.
- As a catalog editor, I want to activate and deactivate drinks or categories so that unavailable catalog items can be hidden without deleting historical data.

### Administrator

- As an administrator, I want to manage users so that only authorized people can manage the catalog.
- As an administrator, I want to assign roles to users so that access is controlled by responsibility.
- As an administrator, I want audit records of catalog changes so that changes can be traced when needed.
- As an administrator, I want standardized errors and validation feedback so that operational issues are easier to diagnose.

## Core Features

### Authentication and Role-Based Access

Users authenticate with email and password. The backend issues JWT tokens after successful login. Passwords must be stored securely using one-way hashing.

Roles:

- `ADMIN`: manages users, categories, and drinks.
- `EDITOR_DE_CATALOGO`: manages categories and drinks.
- `CLIENTE`: views active catalog data only.

### User Management

Administrators can create, list, update, activate, and deactivate users. The first product scope should support controlled user management by administrators rather than open public self-registration.

### Category Management

Administrators and catalog editors can create, list, update, activate, and deactivate drink categories. Categories are not hardcoded; they are managed as product data.

### Drink Management

Administrators and catalog editors can create, list, update, activate, and deactivate drinks.

Each drink includes:

- Name
- Description
- Price
- Category
- Image
- Active/inactive status
- Volume in ml
- Ingredients
- Alcohol content

### Drink Image Handling

Drink images are stored as binary content in PostgreSQL. Catalog list endpoints must not return binary image payloads directly. Drink detail or dedicated image endpoints should allow the future frontend to retrieve the image for display.

### Public Catalog Browsing

Public or client-facing API behavior includes:

- List active drinks with pagination.
- Filter active drinks by category.
- View active drink detail, including image access.

### Audit Trail

Catalog-changing actions must be auditable. The system should record who performed key changes and when they occurred.

## User Experience

This PRD is backend-only, but it supports a future frontend experience centered on visual drink discovery.

Primary future user flow:

1. A client opens the drink catalog frontend.
2. The frontend requests active drinks from the backend.
3. The client filters drinks by category.
4. The client opens a drink detail view.
5. The frontend retrieves the drink image and detail data from the backend.

Admin/editor operational flow:

1. Admin logs in.
2. Admin creates users or assigns roles.
3. Admin/editor creates drink categories.
4. Admin/editor creates drinks with price, ingredients, alcohol content, volume, and image.
5. Admin/editor activates or deactivates drinks and categories instead of deleting them.

Accessibility and frontend UI are out of scope for this PRD, but backend responses must be consistent enough for a future accessible frontend to consume.

## High-Level Technical Constraints

- The first delivery is backend API only.
- The backend must support email/password login and JWT-based authentication.
- The backend must support role-based authorization for `ADMIN`, `EDITOR_DE_CATALOGO`, and `CLIENTE`.
- Drink images must be persisted as binary content in PostgreSQL.
- List endpoints must use pagination.
- List responses must remain lightweight and must not include binary image payloads.
- REST responses must use consistent success and error formats.
- Cache is out of scope for the first version.
- Physical deletion of drinks and categories is out of scope; activation/deactivation is required.
- The system should be structured around the product domain: auth, user, category, drink, image, common error handling, and audit.

## Non-Goals (Out of Scope)

- Frontend implementation.
- Shopping cart.
- Orders.
- Payments.
- Favorites.
- Public client self-registration.
- Product recommendations.
- Inventory control.
- Cache layer.
- External image storage such as S3 or Cloudinary.
- Physical deletion of categories and drinks.
- Multi-tenant support.
- Analytics dashboard.

## Phased Rollout Plan

### MVP (Phase 1)

- Authentication with email/password and JWT.
- Role-based access for ADMIN, EDITOR_DE_CATALOGO, and CLIENTE.
- Admin user management.
- Category management with activation/deactivation.
- Drink management with activation/deactivation.
- Binary drink image storage.
- Public active drink listing with pagination.
- Active drink filtering by category.
- Active drink detail retrieval.
- Standard REST error responses.
- Basic audit trail for catalog changes.
- Automated tests for core behavior.

Success criteria to proceed:

- Admin can log in and manage users.
- Admin/editor can create categories and drinks.
- Admin/editor can attach images to drinks.
- Client can list active drinks and filter by category.
- Inactive drinks and categories do not appear in public catalog responses.
- List responses do not return binary image payloads.

### Phase 2

- Frontend drink catalog.
- Improved image upload UX.
- Search by drink name or ingredient.
- Optional limits and validation policy for image size.
- More complete audit history.

Success criteria to proceed:

- Frontend can consume the backend without API changes.
- Catalog browsing works with real drink images.
- Image handling performs acceptably with realistic catalog data.

### Phase 3

- Orders or cart, if the product evolves into commerce.
- Favorites or personalized customer features.
- External image storage migration if PostgreSQL binary storage becomes a bottleneck.
- Metrics, rate limiting, and operational dashboards.

Success criteria:

- Product direction confirms whether the system remains a catalog or becomes a transactional ordering system.

## Success Metrics

- Admin/editor can complete catalog setup without database-level manual changes.
- Client-facing drink list returns paginated responses consistently.
- Public list responses remain lightweight because image binary data is not embedded.
- Authentication rejects invalid credentials and unauthorized role access.
- Catalog changes are traceable through audit records.
- Core backend tests pass for authentication, authorization, category management, drink management, image retrieval, and public catalog browsing.
- Future frontend can display drink details and images using backend responses.

## Risks and Mitigations

- Risk: Storing binary images in PostgreSQL can increase database size and affect response performance.
  - Mitigation: Keep list responses lightweight and expose images through detail or image-specific access.
- Risk: No image size limit is defined yet.
  - Mitigation: Track this as an open question and revisit before production hardening.
- Risk: Role permissions may become confusing if ADMIN and EDITOR_DE_CATALOGO responsibilities are not clear.
  - Mitigation: Define explicit permission boundaries in the technical specification and tests.
- Risk: Future frontend needs may require additional search or filtering.
  - Mitigation: Keep the MVP focused on active listing, category filtering, and detail retrieval.

## Architecture Decision Records

- ADR-001: Backend-only first delivery — The first product scope delivers API capabilities before frontend implementation.
- ADR-002: Use domain-specific drink catalog modules — The product should use drink-focused domain naming instead of generic product naming.
- ADR-003: Store drink images as binary content in PostgreSQL — Images are stored in the database for the first version.
- ADR-004: Use role-based JWT authentication — Access is controlled through email/password login, JWT tokens, and roles.
- ADR-005: Use activation/deactivation instead of physical deletion — Drinks and categories are hidden instead of deleted.

## Open Questions

- Should the system later allow public client self-registration?
- What maximum image size should be allowed before production launch?
- Should audit records store only actor and timestamp, or also old and new field values?
- Should image retrieval require authentication or be public for active drinks?
