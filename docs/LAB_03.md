# Spring Boot Lab 03 — Validation, Pagination & Centralized Error Handling

> **Note:** Lab 03 extends [LAB_02.md](LAB_02.md) on the same `edu.sst.volunteershifthub` codebase, preserving all 13 endpoint paths, controller method names, and PostgreSQL persistence.

---

## 1. Scope

Lab 03 adds:
- **Jakarta Bean Validation** on request bodies (`@Valid`), path variables (`@Positive`), and query parameters (`@NotBlank`, `@Size`, `@Min`, `@Max`).
- **Explicit PATCH presence tracking** distinguishing omitted fields, explicit `null`s, empty `{}` no-ops, and `[]` tag clearing.
- **Database-backed Pagination** across all 5 collection endpoints sorted by `id` ascending.
- **Custom Exceptions & `GlobalExceptionHandler`** returning a standardized `ErrorResponse` JSON payload.
- **Database-level case-insensitive email uniqueness** via `ux_organizer_profiles_contact_email_lower`.

---

## 2. Technology and Implementation Overview

- **Spring Boot:** `4.2.0` (`spring-boot-starter-validation`, `spring-boot-starter-data-jpa`, `spring-boot-starter-webmvc`)
- **Database:** PostgreSQL (`unison_db`)
- **New / Updated Packages:**
  - `dto`: added `OrganizerProfilePageResponse`, `VolunteerShiftPageResponse`, `ErrorResponse`
  - `exception`: added `OrganizerProfileNotFoundException`, `VolunteerShiftNotFoundException`, `DuplicateOrganizerProfileEmailException`, `InvalidRequestException`, `GlobalExceptionHandler`

---

## 3. Database Tables and JPA Relationships

All four Lab 02 tables (`organizer_profiles`, `organizer_profile_tags`, `volunteer_shifts`, `volunteer_shift_tags`) are preserved.

### Case-Insensitive Email Uniqueness
In addition to `@Column(nullable = false, unique = true)` on `OrganizerProfile.contactEmail`, PostgreSQL enforces case-insensitive uniqueness at the database level:
```sql
CREATE UNIQUE INDEX IF NOT EXISTS ux_organizer_profiles_contact_email_lower
    ON organizer_profiles (LOWER(contact_email));
```
`OrganizerProfileService.saveProfile(...)` catches `DataIntegrityViolationException` and translates it into `DuplicateOrganizerProfileEmailException` (`409 Conflict`).

---

## 4. Repository Methods and Queries

### `OrganizerProfileRepository`
- `Page<OrganizerProfile> findAll(Pageable pageable)` (inherited)
- `Page<OrganizerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable)` — `SELECT DISTINCT o FROM OrganizerProfile o JOIN o.tags t WHERE LOWER(t) = LOWER(:tag)`
- `Optional<OrganizerProfile> findByEmailIgnoreCase(@Param("email") String email)`

### `VolunteerShiftRepository`
- `Page<VolunteerShift> findAll(Pageable pageable)` (inherited)
- `Page<VolunteerShift> findDistinctByTag(@Param("tag") String tag, Pageable pageable)` — `SELECT DISTINCT v FROM VolunteerShift v JOIN v.tags t WHERE LOWER(t) = LOWER(:tag)`
- `Page<VolunteerShift> findByOwner_Id(Long ownerId, Pageable pageable)`

All paged queries receive `PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))`.

---

## 5. DTO Design Decisions

### Validation Rules on Request DTOs
| Field | Rule |
|---|---|
| `organizationName` / `title` | Required, nonblank, `2–100` characters after trimming |
| `contactEmail` | Required, valid email format, max `254` characters |
| `mission` / `description` | Required, nonblank, `5–1000` characters after trimming |
| `tags` | Required array (`0–10` entries), each nonblank and `1–40` characters after trimming |
| `ownerId` | Required for create/replace, positive integer (`> 0`) |

### Pagination & Error DTOs
- `OrganizerProfilePageResponse` / `VolunteerShiftPageResponse`: `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`.
- `ErrorResponse`: `status` (`int`), `message` (`String`), `path` (`String`), `errors` (`Map<String, String>`).

---

## 6. Service-Layer Implementation

- **`OrganizerProfileService`:** `findAll(int page, int size)` and `searchByTag(String tag, int page, int size)` return `OrganizerProfilePageResponse`. `create`, `replace`, and `patch` trim inputs, validate lengths/tags, and translate `DataIntegrityViolationException` to `DuplicateOrganizerProfileEmailException`.
- **`VolunteerShiftService`:** `findAll(int page, int size)`, `searchByTag(String tag, int page, int size)`, and `findByOwnerId(Long ownerId, int page, int size)` return `VolunteerShiftPageResponse`. `findByOwnerId` validates that the owner exists (`OrganizerProfileNotFoundException` -> `404`) before querying shifts.

---

## 7. REST API Endpoint Reference

All 13 Lab 02 endpoints are preserved. The 5 collection endpoints now accept `page` (default `0`, `@Min(0)`) and `size` (default `10`, `@Min(1) @Max(100)`):
- `GET /api/profiles?page=0&size=10`
- `GET /api/profiles/search?tag=...&page=0&size=10` (`tag` required, `@NotBlank`, `1–40` chars)
- `GET /api/listings?page=0&size=10`
- `GET /api/listings/search?tag=...&page=0&size=10` (`tag` required, `@NotBlank`, `1–40` chars)
- `GET /api/listings/by-owner/{ownerId}?page=0&size=10` (`ownerId` `@Positive`)

Single-record endpoints (`GET /{id}`, `PUT /{id}`, `PATCH /{id}`) validate `@Positive Long id`.

---

## 8. Example Request and Response JSON

### Paginated Response (`GET /api/profiles?page=0&size=10`)
```json
{
  "content": [
    {
      "id": 1,
      "organizationName": "River Cleanup Collective",
      "contactEmail": "river-team@example.test",
      "mission": "Organizes riverside cleanups",
      "tags": ["environment", "community"]
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

### Empty / Out-of-Range Page Response
When no records match, `content` is `[]`, `totalElements` is `0`, `totalPages` is `0`, `first` is `true`, and `last` is `true`.

### Validation Error Response (`400 Bad Request`)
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

---

## 9. PUT vs PATCH Behaviour and Null-Handling Policy

- **`PUT`:** Replaces the complete editable state while preserving `id`.
- **`PATCH`:** Uses Jackson setter-based presence flags (`isOrganizationNamePresent()`, `isContactEmailPresent()`, `isMissionPresent()`, `isTagsPresent()`, `isTitlePresent()`, `isDescriptionPresent()`, `isOwnerIdPresent()`):
  - **Omitted fields:** remain unchanged.
  - **Explicit `null` on required fields:** rejected with `400 Bad Request` (`InvalidRequestException`), leaving stored data unchanged.
  - **Empty tags array `[]`:** clears all tags.
  - **Empty JSON object `{}`:** valid no-op returning `200 OK`.

---

## 10. Error Handling and HTTP Status Codes

`GlobalExceptionHandler` (`@RestControllerAdvice`) handles:
| Handler Method | Exception(s) | HTTP Status |
|---|---|---|
| `handleOrganizerProfileNotFound` | `OrganizerProfileNotFoundException` | `404` |
| `handleVolunteerShiftNotFound` | `VolunteerShiftNotFoundException` | `404` |
| `handleDuplicateOrganizerProfileEmail` | `DuplicateOrganizerProfileEmailException` | `409` |
| `handleInvalidRequest` | `InvalidRequestException` | `400` |
| `handleBodyValidation` | `MethodArgumentNotValidException` | `400` |
| `handleParameterValidation` | `ConstraintViolationException` | `400` |
| `handleMalformedRequest` | `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException` | `400` |
| `handleMethodNotAllowed` | `HttpRequestMethodNotSupportedException` | `405` |
| `handleUnsupportedMediaType` | `HttpMediaTypeNotSupportedException` | `415` |
| `catchAll` | `Exception` (logged server-side, returns `"Internal server error"` with `{}`) | `500` |

---

## 11. Verification and Test Results

- `./mvnw clean test`: **4 tests run, 0 failures, 0 errors, 0 skipped** (`contextLoads`, `organizerProfileCrudPaginationSearchAndErrors`, `volunteerShiftCrudPaginationSearchAndOwnerFlows`, `validationAndProtocolErrorHandling`).
- `./mvnw clean package`: **BUILD SUCCESS** (`target/volunteershifthub-0.0.1-SNAPSHOT.jar`).
- See [API_VERIFICATION_REPORT.md](../API_VERIFICATION_REPORT.md) for the full test matrix.

---

## 12. How to Run and Test

```bash
# Run with PostgreSQL (DB_USERNAME defaults to shreyapal, DB_PASSWORD defaults to empty)
./mvnw spring-boot:run

# Run full integration test suite and build JAR
./mvnw clean test
./mvnw clean package
```
