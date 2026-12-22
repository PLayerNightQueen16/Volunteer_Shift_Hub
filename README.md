# UNISON - Volunteer Shift Hub

## Spring Boot Lab 02

## Project Overview
UNISON (Volunteer Shift Hub) is a Spring Boot REST API for managing organizer profiles (`OrganizerProfile`) and their volunteer shift listings (`VolunteerShift`), persisted in PostgreSQL.

## Technology Stack & Requirements
- **Java:** 17+
- **Framework:** Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Jakarta Bean Validation)
- **Database:** PostgreSQL
- **Build Tool:** Maven (via included `./mvnw` wrapper)

## PostgreSQL Setup & Database Configuration
1. Start PostgreSQL locally on port `5432`.
2. Create the `unison_db` database:
   ```sql
   CREATE DATABASE unison_db;
   ```
3. Configure `src/main/resources/application.properties` with your local PostgreSQL credentials if needed:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/unison_db
   spring.datasource.username=${DB_USERNAME:shreyapal}
   spring.datasource.password=${DB_PASSWORD:}
   spring.jpa.hibernate.ddl-auto=update
   ```
   You can override `DB_USERNAME` and `DB_PASSWORD` via environment variables; by default, `DB_USERNAME` falls back to `shreyapal` and `DB_PASSWORD` falls back to an empty string.
4. On startup, Hibernate automatically creates/updates the `organizer_profiles`, `organizer_profile_tags`, `volunteer_shifts`, and `volunteer_shift_tags` tables.

## How to Run the Project
```bash
./mvnw spring-boot:run
```
The API will be available at `http://localhost:8080`.

## API Endpoints (13 Total)

### Organizer Profiles (`/api/profiles`)
| HTTP | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/profiles` | Create organizer profile | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/profiles` | List all organizer profiles | `200 OK` |
| `GET` | `/api/profiles/{id}` | Get organizer profile by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/profiles/{id}` | Replace full editable organizer state | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/profiles/{id}` | Partially update organizer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/profiles/search?tag=...` | Exact, case-insensitive tag search | `200 OK` |

### Volunteer Shifts (`/api/listings`)
| HTTP | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/listings` | Create volunteer shift | `201 Created`, `400 Bad Request`, `404 Not Found` |
| `GET` | `/api/listings` | List all volunteer shifts | `200 OK` |
| `GET` | `/api/listings/{id}` | Get volunteer shift by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/listings/{id}` | Replace full editable shift state | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `PATCH` | `/api/listings/{id}` | Partially update volunteer shift | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `GET` | `/api/listings/search?tag=...` | Exact, case-insensitive tag search | `200 OK` |
| `GET` | `/api/listings/by-owner/{ownerId}` | List shifts for an existing owner | `200 OK`, `404 Not Found` |

## Example Request & Response JSON

### Create Organizer Profile (`POST /api/profiles`)
Request:
```json
{
  "organizationName": "River Cleanup Collective",
  "contactEmail": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "tags": ["environment", "community"]
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "organizationName": "River Cleanup Collective",
  "contactEmail": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "tags": ["environment", "community"]
}
```

### Create Volunteer Shift (`POST /api/listings`)
Request:
```json
{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "tags": ["cleanup", "sorting"],
  "ownerId": 1
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "tags": ["cleanup", "sorting"],
  "ownerId": 1
}
```

## DTO Design Decisions
- Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs are used for both resources so controllers never expose JPA entities directly.
- `CreateRequest` and `ReplaceRequest` validate required fields (`@NotBlank`, `@NotNull`, `@Email`) and exclude server-generated `id`s.
- `VolunteerShiftResponse` represents the organizer relationship using `ownerId` (`Long`) rather than a nested `OrganizerProfile` entity.

## PUT vs PATCH & Explicit Null Handling
- **PUT** replaces the complete editable state of the resource while preserving its generated `id`.
- **PATCH** applies partial updates:
  - **Omitted fields** remain unchanged.
  - **Explicit `null` fields** remain unchanged.
  - **Supplied non-null fields** update the corresponding entity field.
  - Non-null blank values for `organizationName`, `contactEmail`, or `title` return `400 Bad Request`.

## Tag Search & Error Response Behavior
- **Tag Search:** Uses custom JPQL with `DISTINCT` and `LOWER(t) = LOWER(:tag)` for exact, case-insensitive matching. Searches with no matches return an empty JSON array `[]`.
- **Error Responses:**
  - `400 Bad Request` for invalid/blank input.
  - `404 Not Found` for missing profiles, missing shifts, or unknown `ownerId`s (including `GET /api/listings/by-owner/{ownerId}`).
  - `409 Conflict` for duplicate `contactEmail` (case-insensitive).

## Running Tests & Packaging
```bash
./mvnw clean test
./mvnw clean package
```

## Verification Results
- `./mvnw clean test`: **3 tests passed, 0 failures, 0 errors** (`contextLoads`, `organizerProfileCrudSearchAndErrors`, `volunteerShiftCrudSearchAndOwnerFlows` against PostgreSQL `unison_db`).
- `./mvnw clean package`: **BUILD SUCCESS**.
