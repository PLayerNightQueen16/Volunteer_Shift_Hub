# UNISON - Volunteer Shift Hub

Cumulative Spring Boot REST API for managing organizer profiles (`OrganizerProfile`) and volunteer shift listings (`VolunteerShift`), backed by PostgreSQL.

## Lab Documentation
- [Lab 02 — Core Entities, DTOs, Services & REST APIs](docs/LAB_02.md)
- [Lab 03 — Validation, Pagination & Centralized Error Handling](docs/LAB_03.md)

## Technology Stack & Requirements
- **Java:** 17+
- **Framework:** Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Jakarta Bean Validation)
- **Database:** PostgreSQL (`unison_db`)
- **Build Tool:** Maven (`./mvnw`)

## PostgreSQL Setup & Running Locally
1. Start PostgreSQL on port `5432` and create the database:
   ```sql
   CREATE DATABASE unison_db;
   ```
2. Configure `src/main/resources/application.properties` (override `DB_USERNAME` / `DB_PASSWORD` via environment variables if needed; defaults to `shreyapal` and empty password):
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/unison_db
   spring.datasource.username=${DB_USERNAME:shreyapal}
   spring.datasource.password=${DB_PASSWORD:}
   spring.jpa.hibernate.ddl-auto=update
   ```
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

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

## Running Tests & Packaging
```bash
./mvnw clean test
./mvnw clean package
```

## Verification
- `./mvnw clean test`: **4 tests passed, 0 failures, 0 errors** (`BUILD SUCCESS`).
- `./mvnw clean package`: **BUILD SUCCESS**.
- Detailed verification results: [API_VERIFICATION_REPORT.md](API_VERIFICATION_REPORT.md) and [postman_collection.json](postman_collection.json).
