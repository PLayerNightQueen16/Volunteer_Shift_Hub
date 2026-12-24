# UNISON - Volunteer Shift Hub

## Spring Boot Lab 03

## Project Overview
UNISON (Volunteer Shift Hub) is a Spring Boot REST API for managing organizer profiles (`OrganizerProfile`) and their volunteer shift listings (`VolunteerShift`), persisted in PostgreSQL with Jakarta Bean Validation, pagination, and centralized error handling.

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
3. Configure `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/unison_db
   spring.datasource.username=${DB_USERNAME:shreyapal}
   spring.datasource.password=${DB_PASSWORD:}
   spring.jpa.hibernate.ddl-auto=update
   ```
   You can override `DB_USERNAME` and `DB_PASSWORD` via environment variables; by default, `DB_USERNAME` falls back to `shreyapal` and `DB_PASSWORD` falls back to an empty string.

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
| `GET` | `/api/profiles?page=0&size=10` | List organizer profiles (paginated, sorted by `id` ASC) | `200 OK`, `400 Bad Request` |
| `GET` | `/api/profiles/{id}` | Get organizer profile by ID | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `PUT` | `/api/profiles/{id}` | Replace full editable organizer state | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/profiles/{id}` | Partially update organizer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/profiles/search?tag=...&page=0&size=10` | Exact, case-insensitive tag search (paginated) | `200 OK`, `400 Bad Request` |

### Volunteer Shifts (`/api/listings`)
| HTTP | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/listings` | Create volunteer shift | `201 Created`, `400 Bad Request`, `404 Not Found` |
| `GET` | `/api/listings?page=0&size=10` | List volunteer shifts (paginated, sorted by `id` ASC) | `200 OK`, `400 Bad Request` |
| `GET` | `/api/listings/{id}` | Get volunteer shift by ID | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `PUT` | `/api/listings/{id}` | Replace full editable shift state | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `PATCH` | `/api/listings/{id}` | Partially update volunteer shift | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `GET` | `/api/listings/search?tag=...&page=0&size=10` | Exact, case-insensitive tag search (paginated) | `200 OK`, `400 Bad Request` |
| `GET` | `/api/listings/by-owner/{ownerId}?page=0&size=10` | List shifts for an existing owner (paginated) | `200 OK`, `400 Bad Request`, `404 Not Found` |

## Validation Rules
- **Organization name / Shift title:** Required, nonblank, `2–100` characters after trimming.
- **Contact email:** Required, valid email format, max `254` characters, unique (case-insensitive).
- **Mission / Meeting details (`description`):** Required, nonblank, `5–1000` characters after trimming.
- **Tags:** Required array, `0–10` entries, each nonblank and `1–40` characters after trimming.
- **Owner ID:** Required and positive integer (`> 0`).
- **Path IDs:** Positive integer (`> 0`).
- **Pagination:** `page >= 0` (default `0`), `1 <= size <= 100` (default `10`).

## Pagination Response Structure
All 5 collection endpoints return `OrganizerProfilePageResponse` or `VolunteerShiftPageResponse`:
```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

## PUT vs PATCH Behavior
- **PUT** replaces the complete editable state while preserving the generated `id`.
- **PATCH** uses field-presence tracking:
  - **Omitted fields** remain unchanged.
  - **Explicit `null` for required fields** is rejected with `400 Bad Request`.
  - **Empty tags array `[]`** clears all tags.
  - **Empty JSON object `{}`** is a valid no-op.

## Error Response Structure
All errors are handled by `GlobalExceptionHandler` and return `ErrorResponse`:
```json
{
  "status": 400,
  "message": "Request validation failed",
  "path": "/api/profiles",
  "errors": {
    "contactEmail": "Contact email must be valid"
  }
}
```
Unexpected server errors return `500` with `"message": "Internal server error"` and `"errors": {}`.

## Running Tests & Packaging
```bash
./mvnw clean test
./mvnw clean package
```

## Verification Results
- `./mvnw clean test`: **4 tests passed, 0 failures, 0 errors** (`contextLoads`, `organizerProfileCrudPaginationSearchAndErrors`, `volunteerShiftCrudPaginationSearchAndOwnerFlows`, `validationAndProtocolErrorHandling`).
- `./mvnw clean package`: **BUILD SUCCESS**.
