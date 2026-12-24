
package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftPageResponse;
import edu.sst.volunteershifthub.service.VolunteerShiftService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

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
@RequestMapping("/api/listings")
@Validated // NEW: Enables validation of path variables and query parameters.
public class VolunteerShiftController {

    private final VolunteerShiftService volunteerShiftService;

    public VolunteerShiftController(VolunteerShiftService volunteerShiftService) {
        this.volunteerShiftService = volunteerShiftService;
    }

    @PostMapping
    public ResponseEntity<VolunteerShiftResponse> create(
            @Valid @RequestBody VolunteerShiftCreateRequest request) {
        VolunteerShiftResponse response = volunteerShiftService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //Add pagination parameters and paginated response
    @GetMapping
    public ResponseEntity<VolunteerShiftPageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(volunteerShiftService.findAll(page, size));
    }

    //Add positive ID validation
    @GetMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> findById(
            @PathVariable @Positive Long id) {
        return ResponseEntity.ok(volunteerShiftService.findById(id));
    }

    //Add positive ID validation
    @PutMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> replace(
            @PathVariable @Positive Long id,
            @Valid @RequestBody VolunteerShiftReplaceRequest request) {
        return ResponseEntity.ok(volunteerShiftService.replace(id, request));
    }

    //Add positive ID validation
    @PatchMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> patch(
            @PathVariable @Positive Long id,
            @Valid @RequestBody VolunteerShiftPatchRequest request) {
        return ResponseEntity.ok(volunteerShiftService.patch(id, request));
    }

    //Add tag validation and pagination
    @GetMapping("/search")
    public ResponseEntity<VolunteerShiftPageResponse> searchByTag(
            @RequestParam @NotBlank @Size(min = 1, max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(volunteerShiftService.searchByTag(tag, page, size));
    }

    //Add positive owner ID validation and pagination
    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<VolunteerShiftPageResponse> findByOwnerId(
            @PathVariable @Positive Long ownerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(volunteerShiftService.findByOwnerId(ownerId, page, size));
    }
}
