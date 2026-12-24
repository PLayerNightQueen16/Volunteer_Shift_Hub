# Spring Boot Lab 02 — Core Entities, DTOs, Services & REST APIs

## Scope
Lab 02 established the two persisted modules (`OrganizerProfile` and `VolunteerShift`), their JPA relationships, custom JPQL repositories, separate request/response DTOs, services, and all 13 REST endpoints.

## Database Tables
On startup, Hibernate (`spring.jpa.hibernate.ddl-auto=update`) creates/updates:
- `organizer_profiles`
- `organizer_profile_tags`
- `volunteer_shifts`
- `volunteer_shift_tags`

## DTO Design Decisions
- Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs are used for both resources so controllers never expose JPA entities directly.
- `CreateRequest` and `ReplaceRequest` validate required fields and exclude server-generated `id`s.
- `VolunteerShiftResponse` represents the organizer relationship using `ownerId` (`Long`) rather than a nested `OrganizerProfile` entity.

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
