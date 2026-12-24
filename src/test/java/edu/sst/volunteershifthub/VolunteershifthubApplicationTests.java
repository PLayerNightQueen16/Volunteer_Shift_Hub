package edu.sst.volunteershifthub;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import edu.sst.volunteershifthub.dto.ErrorResponse;
import edu.sst.volunteershifthub.exception.GlobalExceptionHandler;

@SpringBootTest(classes = VolunteerShiftHubApplication.class)
@AutoConfigureMockMvc
@Transactional
class VolunteershifthubApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private GlobalExceptionHandler globalExceptionHandler;

	@Test
	void contextLoads() {
	}

	@Test
	void organizerProfileCrudPaginationSearchAndErrors() throws Exception {
		String createJson = """
				{
				  "organizationName": "Green Earth Collective",
				  "contactEmail": "contact@greenearth.org",
				  "mission": "Restoring urban parks",
				  "tags": ["Environment", "Community"]
				}
				""";

		// POST create -> 201 Created
		MvcResult createResult = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.organizationName", is("Green Earth Collective")))
				.andExpect(jsonPath("$.contactEmail", is("contact@greenearth.org")))
				.andExpect(jsonPath("$.mission", is("Restoring urban parks")))
				.andReturn();

		Long profileId = ((Number) JsonPath.read(createResult.getResponse().getContentAsString(), "$.id")).longValue();

		// Duplicate email (exact and different casing) -> 409 Conflict
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createJson))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status", is(409)));

		String caseDuplicateJson = """
				{
				  "organizationName": "Other Org",
				  "contactEmail": "CONTACT@GreenEarth.ORG",
				  "mission": "Duplicate test",
				  "tags": []
				}
				""";
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(caseDuplicateJson))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status", is(409)));

		// Invalid POST -> 400 Bad Request
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"organizationName\": \"\", \"contactEmail\": \"not-an-email\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status", is(400)))
				.andExpect(jsonPath("$.errors").isMap());

		// GET all paginated -> 200 OK
		mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id", hasItem(profileId.intValue())))
				.andExpect(jsonPath("$.page", is(0)))
				.andExpect(jsonPath("$.size", is(10)))
				.andExpect(jsonPath("$.totalElements").isNumber())
				.andExpect(jsonPath("$.totalPages").isNumber())
				.andExpect(jsonPath("$.first", is(true)));

		// GET by ID -> 200 OK
		mockMvc.perform(get("/api/profiles/" + profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(profileId.intValue())));

		// Invalid ID -> 400 Bad Request
		mockMvc.perform(get("/api/profiles/0"))
				.andExpect(status().isBadRequest());

		// Missing profile -> 404 Not Found
		mockMvc.perform(get("/api/profiles/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status", is(404)));

		// Mixed-case tag search paginated -> 200 OK
		mockMvc.perform(get("/api/profiles/search").param("tag", "eNvIrOnMeNt"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id", hasItem(profileId.intValue())))
				.andExpect(jsonPath("$.page", is(0)))
				.andExpect(jsonPath("$.size", is(10)));

		// Search with no results -> empty content, first=true, last=true, totalPages=0
		mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent-tag"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(0)))
				.andExpect(jsonPath("$.totalElements", is(0)))
				.andExpect(jsonPath("$.totalPages", is(0)))
				.andExpect(jsonPath("$.first", is(true)))
				.andExpect(jsonPath("$.last", is(true)));

		// Out-of-range page -> 200 OK with empty content
		mockMvc.perform(get("/api/profiles").param("page", "999").param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(0)));

		// PATCH empty object {} -> valid no-op
		mockMvc.perform(patch("/api/profiles/" + profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.organizationName", is("Green Earth Collective")));

		// PATCH explicit null on required field -> 400 Bad Request, data unchanged
		mockMvc.perform(patch("/api/profiles/" + profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"organizationName\": null}"))
				.andExpect(status().isBadRequest());

		// Verify data unchanged after rejected PATCH
		mockMvc.perform(get("/api/profiles/" + profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.organizationName", is("Green Earth Collective")));

		// PATCH mission and empty tags [] -> clears tags, preserves other fields
		String patchJson = """
				{
				  "mission": "Restoring urban parks and rivers",
				  "tags": []
				}
				""";
		mockMvc.perform(patch("/api/profiles/" + profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(patchJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.organizationName", is("Green Earth Collective")))
				.andExpect(jsonPath("$.contactEmail", is("contact@greenearth.org")))
				.andExpect(jsonPath("$.mission", is("Restoring urban parks and rivers")))
				.andExpect(jsonPath("$.tags", hasSize(0)));

		// PUT replace -> replaces full editable state
		String putJson = """
				{
				  "organizationName": "Green Earth Alliance",
				  "contactEmail": "hello@greenearth.org",
				  "mission": "Global reforestation",
				  "tags": ["Climate"]
				}
				""";
		mockMvc.perform(put("/api/profiles/" + profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(putJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(profileId.intValue())))
				.andExpect(jsonPath("$.organizationName", is("Green Earth Alliance")))
				.andExpect(jsonPath("$.contactEmail", is("hello@greenearth.org")))
				.andExpect(jsonPath("$.mission", is("Global reforestation")))
				.andExpect(jsonPath("$.tags", hasSize(1)));
	}

	@Test
	void volunteerShiftCrudPaginationSearchAndOwnerFlows() throws Exception {
		String profileJson = """
				{
				  "organizationName": "City Food Bank",
				  "contactEmail": "help@cityfoodbank.org",
				  "mission": "Fighting hunger",
				  "tags": ["Food", "Community"]
				}
				""";

		MvcResult profileResult = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(profileJson))
				.andExpect(status().isCreated())
				.andReturn();

		Long ownerId = ((Number) JsonPath.read(profileResult.getResponse().getContentAsString(), "$.id")).longValue();

		// Existing owner with no shifts -> paginated empty content
		mockMvc.perform(get("/api/listings/by-owner/" + ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(0)))
				.andExpect(jsonPath("$.totalElements", is(0)))
				.andExpect(jsonPath("$.first", is(true)))
				.andExpect(jsonPath("$.last", is(true)));

		// Create shift with unknown owner -> 404 Not Found
		String unknownOwnerShift = """
				{
				  "title": "Morning Pantry",
				  "description": "Meet at 8am at Main St",
				  "tags": ["Food"],
				  "ownerId": 999999
				}
				""";
		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content(unknownOwnerShift))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status", is(404)));

		// Create shift with existing owner -> 201 Created
		String validShift = """
				{
				  "title": "Morning Pantry",
				  "description": "Meet at 8am at Main St",
				  "tags": ["Food", "Sorting"],
				  "ownerId": %d
				}
				""".formatted(ownerId);

		MvcResult shiftResult = mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validShift))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.ownerId", is(ownerId.intValue())))
				.andExpect(jsonPath("$.title", is("Morning Pantry")))
				.andReturn();

		Long shiftId = ((Number) JsonPath.read(shiftResult.getResponse().getContentAsString(), "$.id")).longValue();

		// GET all paginated -> 200 OK
		mockMvc.perform(get("/api/listings").param("page", "0").param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id", hasItem(shiftId.intValue())))
				.andExpect(jsonPath("$.page", is(0)))
				.andExpect(jsonPath("$.size", is(10)));

		// GET by ID -> 200 OK (verify DTO fields, no nested owner entity)
		mockMvc.perform(get("/api/listings/" + shiftId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(shiftId.intValue())))
				.andExpect(jsonPath("$.title", is("Morning Pantry")))
				.andExpect(jsonPath("$.description", is("Meet at 8am at Main St")))
				.andExpect(jsonPath("$.tags", hasSize(2)))
				.andExpect(jsonPath("$.ownerId", is(ownerId.intValue())))
				.andExpect(jsonPath("$.owner").doesNotExist());

		// Missing shift -> 404 Not Found
		mockMvc.perform(get("/api/listings/999999"))
				.andExpect(status().isNotFound());

		// Find by owner paginated -> 200 OK
		mockMvc.perform(get("/api/listings/by-owner/" + ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.content[0].id", is(shiftId.intValue())));

		// Find by unknown owner -> 404 Not Found
		mockMvc.perform(get("/api/listings/by-owner/999999"))
				.andExpect(status().isNotFound());

		// Mixed-case tag search -> 200 OK
		mockMvc.perform(get("/api/listings/search").param("tag", "sOrTiNg"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id", hasItem(shiftId.intValue())));

		// Search with no results -> empty content
		mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent-tag"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(0)));

		// PATCH explicit null on description -> 400 Bad Request
		mockMvc.perform(patch("/api/listings/" + shiftId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"description\": null}"))
				.andExpect(status().isBadRequest());

		// PATCH only title -> preserves other fields
		mockMvc.perform(patch("/api/listings/" + shiftId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"Afternoon Pantry\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title", is("Afternoon Pantry")))
				.andExpect(jsonPath("$.description", is("Meet at 8am at Main St")))
				.andExpect(jsonPath("$.ownerId", is(ownerId.intValue())))
				.andExpect(jsonPath("$.tags", hasSize(2)));

		// PUT replace -> replaces full editable state
		String putShift = """
				{
				  "title": "Evening Pantry",
				  "description": "Meet at 5pm at Side Door",
				  "tags": ["Evening"],
				  "ownerId": %d
				}
				""".formatted(ownerId);
		mockMvc.perform(put("/api/listings/" + shiftId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(putShift))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(shiftId.intValue())))
				.andExpect(jsonPath("$.title", is("Evening Pantry")))
				.andExpect(jsonPath("$.description", is("Meet at 5pm at Side Door")))
				.andExpect(jsonPath("$.tags", hasSize(1)));

		// Invalid input -> 400 Bad Request
		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\": \"\", \"ownerId\": " + ownerId + "}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void validationAndProtocolErrorHandling() throws Exception {
		// Invalid page and size -> 400
		mockMvc.perform(get("/api/profiles").param("page", "-1").param("size", "10"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/listings").param("page", "0").param("size", "101"))
				.andExpect(status().isBadRequest());

		// Malformed JSON -> 400
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{bad-json"))
				.andExpect(status().isBadRequest());

		// Missing required query param -> 400
		mockMvc.perform(get("/api/profiles/search"))
				.andExpect(status().isBadRequest());

		// Wrong parameter type -> 400
		mockMvc.perform(get("/api/profiles/abc"))
				.andExpect(status().isBadRequest());

		// Unsupported HTTP method -> 405
		mockMvc.perform(delete("/api/profiles"))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.status", is(405)));

		// Unsupported media type -> 415
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.TEXT_PLAIN)
						.content("plain text"))
				.andExpect(status().isUnsupportedMediaType())
				.andExpect(jsonPath("$.status", is(415)));

		// Safe 500 response from catchAll
		HttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles");
		var response = globalExceptionHandler.catchAll(new RuntimeException("Simulated failure"), request);
		ErrorResponse body = response.getBody();
		org.junit.jupiter.api.Assertions.assertEquals(500, response.getStatusCode().value());
		org.junit.jupiter.api.Assertions.assertNotNull(body);
		org.junit.jupiter.api.Assertions.assertEquals("Internal server error", body.getMessage());
		org.junit.jupiter.api.Assertions.assertTrue(body.getErrors().isEmpty());
	}
}
