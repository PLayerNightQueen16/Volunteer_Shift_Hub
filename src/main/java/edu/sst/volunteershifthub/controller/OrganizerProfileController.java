
package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.dto.OrganizerProfilePageResponse;
import edu.sst.volunteershifthub.service.OrganizerProfileService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max; 
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

//Don't need anymore as responses are paginated now
//import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
@Validated //Enables validation of path variables and query parameters
public class OrganizerProfileController {

    private final OrganizerProfileService organizerProfileService;

    public OrganizerProfileController(OrganizerProfileService organizerProfileService) {
        this.organizerProfileService = organizerProfileService;
    }

    @PostMapping
    public ResponseEntity<OrganizerProfileResponse> create(
            @Valid @RequestBody OrganizerProfileCreateRequest request) {
        OrganizerProfileResponse response = organizerProfileService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //Add pagination parameters and paginated response
    @GetMapping
    public ResponseEntity<OrganizerProfilePageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(organizerProfileService.findAll(page, size));
    }

    //Add positive ID validation
    @GetMapping("/{id}")
    public ResponseEntity<OrganizerProfileResponse> findById(
            @PathVariable @Positive Long id) {
        return ResponseEntity.ok(organizerProfileService.findById(id));
    }

    //Add positive ID validation
    @PutMapping("/{id}")
    public ResponseEntity<OrganizerProfileResponse> replace(
            @PathVariable @Positive Long id,
            @Valid @RequestBody OrganizerProfileReplaceRequest request) {
        return ResponseEntity.ok(organizerProfileService.replace(id, request));
    }

    //Add positive ID validation
    @PatchMapping("/{id}")
    public ResponseEntity<OrganizerProfileResponse> patch(
            @PathVariable @Positive Long id,
            @Valid @RequestBody OrganizerProfilePatchRequest request) {
        return ResponseEntity.ok(organizerProfileService.patch(id, request));
    }

    //Add tag validation and pagination
    @GetMapping("/search")
    public ResponseEntity<OrganizerProfilePageResponse> searchByTag(
            @RequestParam @NotBlank @Size(min = 1, max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(organizerProfileService.searchByTag(tag, page, size));
    }
}