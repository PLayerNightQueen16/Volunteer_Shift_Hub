# API Verification Report — UNISON (Volunteer Shift Hub)

**Environment:**
- Application: `VolunteerShiftHubApplication` (`target/volunteershifthub-0.0.1-SNAPSHOT.jar`) running on `http://localhost:8080`
- Database: PostgreSQL (`jdbc:postgresql://localhost:5432/unison_db`)
- Verification Method: Live HTTP requests via `curl` against the running Spring Boot application (no mocked controllers)

---

## 1. All 13 Required Endpoints

| HTTP | Endpoint | Test Scenario | Expected Status | Actual Status | Result |
|---|---|---|---|---|---|
| `POST` | `/api/profiles` | Create organizer profile (`id=11`) | `201` | `201` | PASS |
| `GET` | `/api/profiles` | List all organizer profiles | `200` | `200` | PASS |
| `GET` | `/api/profiles/{id}` | Retrieve profile `11` | `200` | `200` | PASS |
| `PUT` | `/api/profiles/{id}` | Replace full editable state of profile `11` | `200` | `200` | PASS |
| `PATCH` | `/api/profiles/{id}` | Partial update of `mission` with explicit `null` `organizationName` | `200` | `200` | PASS |
| `GET` | `/api/profiles/search?tag=EnViRoNmEnT` | Mixed-case tag search | `200` | `200` | PASS |
| `POST` | `/api/listings` | Create volunteer shift (`id=6`) under owner `11` | `201` | `201` | PASS |
| `GET` | `/api/listings` | List all volunteer shifts | `200` | `200` | PASS |
| `GET` | `/api/listings/{id}` | Retrieve shift `6` | `200` | `200` | PASS |
| `PUT` | `/api/listings/{id}` | Replace full editable state of shift `6` | `200` | `200` | PASS |
| `PATCH` | `/api/listings/{id}` | Partial update of `title` with explicit `null` `description` | `200` | `200` | PASS |
| `GET` | `/api/listings/search?tag=ClEaNuP` | Mixed-case tag search | `200` | `200` | PASS |
| `GET` | `/api/listings/by-owner/{ownerId}` | Retrieve shifts for owner `11` | `200` | `200` | PASS |

---

## 2. Negative & Edge-Case Scenarios

| HTTP | Endpoint | Test Scenario | Expected Status | Actual Status | Result |
|---|---|---|---|---|---|
| `POST` | `/api/profiles` | Duplicate `contactEmail` | `409` | `409` | PASS |
| `POST` | `/api/profiles` | Blank `organizationName` and invalid `contactEmail` | `400` | `400` | PASS |
| `GET` | `/api/profiles/999999` | Nonexistent profile ID | `404` | `404` | PASS |
| `GET` | `/api/profiles/search?tag=nonexistent` | Nonexistent tag returns `[]` | `200` (`[]`) | `200` (`[]`) | PASS |
| `POST` | `/api/listings` | Nonexistent `ownerId` (`999999`) | `404` | `404` | PASS |
| `POST` | `/api/listings` | Blank `title` | `400` | `400` | PASS |
| `GET` | `/api/listings/999999` | Nonexistent shift ID | `404` | `404` | PASS |
| `GET` | `/api/listings/search?tag=nonexistent` | Nonexistent tag returns `[]` | `200` (`[]`) | `200` (`[]`) | PASS |
| `GET` | `/api/listings/by-owner/999999` | Nonexistent owner ID | `404` | `404` | PASS |
| `GET` | `/api/listings/by-owner/{ownerId}` | Existing owner with no shifts returns `[]` | `200` (`[]`) | `200` (`[]`) | PASS |

---

## 3. PATCH Behavior & Explicit Null Handling

- **`PATCH /api/profiles/11`** with `{"organizationName": null, "mission": "Updated riverside mission"}`:
  - `mission` updated to `"Updated riverside mission"`.
  - `organizationName` remained `"River Cleanup Alliance"` (explicit `null` did not overwrite).
  - `contactEmail` and `tags` remained unchanged.
- **`PATCH /api/listings/6`** with `{"title": "Afternoon riverside sorting", "description": null}`:
  - `title` updated to `"Afternoon riverside sorting"`.
  - `description` remained `"Saturday 10:00 at north gate"` (explicit `null` did not overwrite).
  - `tags` and `ownerId` remained unchanged.

---

## 4. Restart Persistence Verification

1. Created organizer profile `id=11` and volunteer shift `id=6` (`ownerId=11`).
2. Stopped the Spring Boot application.
3. Restarted `VolunteerShiftHubApplication` on port `8080`.
4. Executed:
   - `GET /api/profiles/11` -> `200 OK` (returned persisted profile `11`)
   - `GET /api/listings/6` -> `200 OK` (returned persisted shift `6` with `ownerId: 11`)
   - `GET /api/listings/by-owner/11` -> `200 OK` (returned `[shift 6]`)
5. **Result:** **PASS** — both records and their owner relationship survived the application restart in PostgreSQL.
