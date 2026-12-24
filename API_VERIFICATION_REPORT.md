# API Verification Report — UNISON (Volunteer Shift Hub — Lab 03)

**Environment:**
- Application: `VolunteerShiftHubApplication`
- Database: PostgreSQL (`jdbc:postgresql://localhost:5432/unison_db`)
- Verification Method: Automated `MockMvc` integration tests (`./mvnw clean test`) against PostgreSQL

---

## 1. Integration Test Suite (`VolunteershifthubApplicationTests`)

| Test Method | Coverage | Result |
|---|---|---|
| `contextLoads` | Spring Boot context startup & PostgreSQL (`unison_db`) connection | PASS |
| `organizerProfileCrudPaginationSearchAndErrors` | `POST` (`201`), duplicate email (`409`, exact & case-insensitive), invalid `POST` (`400`), `GET` paginated (`page`, `size`, `totalElements`, `totalPages`, `first`), `GET/{id}` (`200`), invalid ID `0` (`400`), missing ID (`404`), mixed-case tag search (`200`), empty search (`content=[]`, `totalPages=0`, `first=true`, `last=true`), out-of-range page (`999`), `PATCH {}` no-op, `PATCH` explicit `null` rejected (`400`) & data unchanged, `PATCH` `tags: []` clears tags, `PUT` full replace | PASS |
| `volunteerShiftCrudPaginationSearchAndOwnerFlows` | Existing owner with no shifts (`content=[]`, `first=true`, `last=true`), unknown owner on `POST` (`404`), `POST` (`201`), `GET` paginated, `GET/{id}` DTO fields & no nested `owner` entity, missing shift (`404`), `GET /by-owner/{ownerId}` (`200` & `404`), mixed-case tag search, empty search, `PATCH` explicit `null` rejected (`400`), `PATCH` partial update preserving other fields, `PUT` full replace, invalid `POST` (`400`) | PASS |
| `validationAndProtocolErrorHandling` | Invalid `page=-1` (`400`), invalid `size=101` (`400`), malformed JSON (`400`), missing query param (`400`), wrong param type `abc` (`400`), unsupported HTTP method `DELETE` (`405`), unsupported media type `text/plain` (`415`), `GlobalExceptionHandler.catchAll` safe `500` (`Internal server error`, empty `errors`) | PASS |

---

## 2. Maven Build & Test Results
- `./mvnw clean test`: **4 tests run, 0 failures, 0 errors, 0 skipped** (`BUILD SUCCESS`)
- `./mvnw clean package`: **BUILD SUCCESS** (`target/volunteershifthub-0.0.1-SNAPSHOT.jar`)
