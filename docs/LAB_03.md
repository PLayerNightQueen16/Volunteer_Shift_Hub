# Spring Boot Lab 03 — Validation, Pagination & Centralized Error Handling

## Scope
Lab 03 extends Lab 02 with Jakarta Bean Validation, paginated collection endpoints, field-presence tracking for `PATCH`, database-level case-insensitive email uniqueness (`ux_organizer_profiles_contact_email_lower`), and centralized exception handling (`GlobalExceptionHandler` + `ErrorResponse`).

## Validation Rules
- **Organization name / Shift title:** Required, nonblank, `2–100` characters after trimming.
- **Contact email:** Required, valid email format, max `254` characters, unique (case-insensitive).
- **Mission / Meeting details (`description`):** Required, nonblank, `5–1000` characters after trimming.
- **Tags:** Required array, `0–10` entries, each nonblank and `1–40` characters after trimming.
- **Owner ID:** Required and positive integer (`> 0`).
- **Path IDs:** Positive integer (`> 0`).
- **Pagination:** `page >= 0` (default `0`), `1 <= size <= 100` (default `10`).

## Pagination Response Structure
All 5 collection endpoints (`GET /api/profiles`, `GET /api/profiles/search`, `GET /api/listings`, `GET /api/listings/search`, `GET /api/listings/by-owner/{ownerId}`) return `OrganizerProfilePageResponse` or `VolunteerShiftPageResponse` sorted by `id` ascending:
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
