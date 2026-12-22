package edu.sst.volunteershifthub;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = VolunteerShiftHubApplication.class)
@AutoConfigureMockMvc
@Transactional
class VolunteershifthubApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void organizerProfileCrudSearchAndErrors() throws Exception {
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
				.andExpect(status().isConflict());

		String caseDuplicateJson = """
				{
				  "organizationName": "Other Org",
				  "contactEmail": "CONTACT@GreenEarth.ORG",
				  "mission": "Duplicate test"
				}
				""";
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(caseDuplicateJson))
				.andExpect(status().isConflict());

		// Invalid input -> 400 Bad Request
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"organizationName\": \"\", \"contactEmail\": \"not-an-email\"}"))
				.andExpect(status().isBadRequest());

		// GET all -> 200 OK
		mockMvc.perform(get("/api/profiles"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItem(profileId.intValue())));

		// GET by ID -> 200 OK
		mockMvc.perform(get("/api/profiles/" + profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(profileId.intValue())));

		// Missing profile -> 404 Not Found
		mockMvc.perform(get("/api/profiles/999999"))
				.andExpect(status().isNotFound());

		// Mixed-case tag search -> 200 OK
		mockMvc.perform(get("/api/profiles/search").param("tag", "eNvIrOnMeNt"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItem(profileId.intValue())));

		// Search with no results -> empty JSON array
		mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent-tag"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		// PATCH only mission, with explicit null on organizationName -> preserves other fields
		String patchJson = """
				{
				  "organizationName": null,
				  "mission": "Restoring urban parks and rivers"
				}
				""";
		mockMvc.perform(patch("/api/profiles/" + profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(patchJson))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.organizationName", is("Green Earth Collective")))
				.andExpect(jsonPath("$.contactEmail", is("contact@greenearth.org")))
				.andExpect(jsonPath("$.mission", is("Restoring urban parks and rivers")))
				.andExpect(jsonPath("$.tags", hasSize(2)));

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
	void volunteerShiftCrudSearchAndOwnerFlows() throws Exception {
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

		// Existing owner with no shifts -> empty array
		mockMvc.perform(get("/api/listings/by-owner/" + ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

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
				.andExpect(status().isNotFound());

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

		// GET all -> 200 OK
		mockMvc.perform(get("/api/listings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItem(shiftId.intValue())));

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

		// Find by owner -> 200 OK
		mockMvc.perform(get("/api/listings/by-owner/" + ownerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id", is(shiftId.intValue())));

		// Find by unknown owner -> 404 Not Found
		mockMvc.perform(get("/api/listings/by-owner/999999"))
				.andExpect(status().isNotFound());

		// Mixed-case tag search -> 200 OK
		mockMvc.perform(get("/api/listings/search").param("tag", "sOrTiNg"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));

		// Search with no results -> empty array
		mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent-tag"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		// PATCH only title, with explicit null on description -> preserves other fields
		String patchShift = """
				{
				  "title": "Afternoon Pantry",
				  "description": null
				}
				""";
		mockMvc.perform(patch("/api/listings/" + shiftId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(patchShift))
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
}
