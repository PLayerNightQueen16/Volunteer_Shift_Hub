
package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftPageResponse; //Pagination response
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.exception.VolunteerShiftNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VolunteerShiftService {

    private final VolunteerShiftRepository volunteerShiftRepository;
    private final OrganizerProfileRepository organizerProfileRepository;

    public VolunteerShiftService(
            VolunteerShiftRepository volunteerShiftRepository,
            OrganizerProfileRepository organizerProfileRepository) {
        this.volunteerShiftRepository = volunteerShiftRepository;
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {

        //Normalize and validate values before saving
        String title = normalize(request.getTitle());
        String description = normalize(request.getDescription());

        validateLength(title, 2, 100, "Title");
        validateLength(description, 5, 1000, "Meeting details");
        validateTags(request.getTags());

        OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());

        VolunteerShift shift = new VolunteerShift();
        shift.setTitle(title);
        shift.setDescription(description);
        shift.setTags(copyTags(request.getTags()));
        shift.setOwner(owner);

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    //Return paginated response instead of a List
    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse findAll(int page, int size) {

        Pageable pageable = createPageable(page, size);

        Page<VolunteerShift> result = volunteerShiftRepository.findAll(pageable);

        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        VolunteerShift shift = getShiftOrThrow(id);
        return toResponse(shift);
    }

    @Transactional
    public VolunteerShiftResponse replace(
            Long id, VolunteerShiftReplaceRequest request) {

        VolunteerShift shift = getShiftOrThrow(id);

        //Normalize and validate replacement values
        String title = normalize(request.getTitle());
        String description = normalize(request.getDescription());

        validateLength(title, 2, 100, "Title");
        validateLength(description, 5, 1000, "Meeting details");
        validateTags(request.getTags());

        OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());

        shift.setTitle(title);
        shift.setDescription(description);
        shift.setTags(copyTags(request.getTags()));
        shift.setOwner(owner);

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    @Transactional
    public VolunteerShiftResponse patch(
            Long id, VolunteerShiftPatchRequest request) {

        VolunteerShift shift = getShiftOrThrow(id);

        //Use presence flags to distinguish omitted fields from null

        if (request.isTitlePresent()) {
            String title = normalize(request.getTitle());
            validateLength(title, 2, 100, "Title");
            shift.setTitle(title);
        }

        if (request.isDescriptionPresent()) {
            String description = normalize(request.getDescription());
            validateLength(description, 5, 1000, "Meeting details");
            shift.setDescription(description);
        }

        if (request.isTagsPresent()) {
            validateTags(request.getTags());
            shift.setTags(copyTags(request.getTags()));
        }

        if (request.isOwnerIdPresent()) {
            if (request.getOwnerId() == null || request.getOwnerId() <= 0) {
                throw new InvalidRequestException("Owner ID must be a positive integer");
            }
            OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());
            shift.setOwner(owner);
        }

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    //Tag search now supports pagination
    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse searchByTag(
            String tag, int page, int size) {

        String normalizedTag = normalize(tag);
        validateLength(normalizedTag, 1, 40, "Tag");

        Pageable pageable = createPageable(page, size);

        Page<VolunteerShift> result = volunteerShiftRepository.findDistinctByTag(
                normalizedTag, pageable);

        return toPageResponse(result);
    }

    //Owner search now supports pagination
    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse findByOwnerId(
            Long ownerId, int page, int size) {

        // A nonexistent owner should return 404
        getOwnerOrThrow(ownerId);

        Pageable pageable = createPageable(page, size);

        Page<VolunteerShift> result = volunteerShiftRepository.findByOwner_Id(ownerId, pageable);

        return toPageResponse(result);
    }

    //Find a shift or throw a custom 404 exception
    private VolunteerShift getShiftOrThrow(Long id) {
        return volunteerShiftRepository.findById(id)
                .orElseThrow(() -> new VolunteerShiftNotFoundException(
                        "Volunteer shift not found with ID: " + id));
    }

    //Use custom exception for missing organizer profiles
    private OrganizerProfile getOwnerOrThrow(Long ownerId) {
        return organizerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new OrganizerProfileNotFoundException(
                        "Organizer profile not found with ID: " + ownerId));
    }

    //Create a pageable request sorted by ID ascending
    private Pageable createPageable(int page, int size) {

        if (page < 0) {
            throw new InvalidRequestException(
                    "Page must be greater than or equal to 0");
        }

        if (size < 1 || size > 100) {
            throw new InvalidRequestException(
                    "Size must be between 1 and 100");
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id"));
    }

    //Convert Spring's Page into our custom response DTO
    private VolunteerShiftPageResponse toPageResponse(
            Page<VolunteerShift> result) {

        List<VolunteerShiftResponse> content = result.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        //An empty result set is both first and last
        boolean empty = result.getTotalElements() == 0;

        return new VolunteerShiftPageResponse(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                empty || result.isFirst(),
                empty || result.isLast());
    }

    //Trim incoming strings
    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    //Validate a string's length after trimming
    private void validateLength(
            String value, int min, int max, String fieldName) {

        if (value == null
                || value.length() < min
                || value.length() > max) {

            throw new InvalidRequestException(
                    fieldName + " must be between "
                            + min + " and " + max + " characters");
        }
    }

    //Validate tags before saving
    private void validateTags(Set<String> tags) {

        if (tags == null) {
            throw new InvalidRequestException("Tags are required");
        }

        if (tags.size() > 10) {
            throw new InvalidRequestException(
                    "Maximum 10 tags are allowed");
        }

        for (String tag : tags) {
            String normalizedTag = normalize(tag);
            validateLength(normalizedTag, 1, 40, "Each tag");
        }
    }

    //Store trimmed tags
    private Set<String> copyTags(Set<String> tags) {

        if (tags == null) {
            return new HashSet<>();
        }

        Set<String> normalizedTags = new HashSet<>();

        for (String tag : tags) {
            normalizedTags.add(normalize(tag));
        }

        return normalizedTags;
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {

        Set<String> tags = shift.getTags() == null
                ? Set.of()
                : new HashSet<>(shift.getTags());

        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                tags,
                shift.getOwner().getId());
    }
}