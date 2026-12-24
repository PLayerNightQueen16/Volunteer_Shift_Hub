
package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.dto.OrganizerProfilePageResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.DuplicateOrganizerProfileEmailException;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;

import java.util.HashSet;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository organizerProfileRepository;

    public OrganizerProfileService(OrganizerProfileRepository organizerProfileRepository) {
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {

        //Normalize strings before checking or saving them
        String email = normalize(request.getContactEmail());

        checkDuplicateEmail(email, null);

        OrganizerProfile profile = new OrganizerProfile();
        profile.setOrganizationName(normalize(request.getOrganizationName()));
        profile.setContactEmail(email);
        profile.setMission(normalize(request.getMission()));
        profile.setTags(copyTags(request.getTags()));

        return toResponse(saveProfile(profile));
    }

    //Returns a paginated response instead of a List
    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = createPageable(page, size);
        Page<OrganizerProfile> result = organizerProfileRepository.findAll(pageable);

        return toPageResponse(result);
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        return toResponse(getProfileOrThrow(id));
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile profile = getProfileOrThrow(id);

        String email = normalize(request.getContactEmail());
        checkDuplicateEmail(email, id);

        profile.setOrganizationName(normalize(request.getOrganizationName()));
        profile.setContactEmail(email);
        profile.setMission(normalize(request.getMission()));
        profile.setTags(copyTags(request.getTags()));

        return toResponse(saveProfile(profile));
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile profile = getProfileOrThrow(id);

        //Use presence flags to distinguish omitted fields from explicit null
        if (request.isOrganizationNamePresent()) {
            String name = normalize(request.getOrganizationName());
            validateLength(name, 2, 100, "Organization name");
            profile.setOrganizationName(name);
        }

        if (request.isContactEmailPresent()) {
            String email = normalize(request.getContactEmail());

            if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || email.length() > 254) {
                throw new InvalidRequestException("Contact email must be valid");
            }

            checkDuplicateEmail(email, id);
            profile.setContactEmail(email);
        }

        if (request.isMissionPresent()) {
            String mission = normalize(request.getMission());
            validateLength(mission, 5, 1000, "Mission");
            profile.setMission(mission);
        }

        if (request.isTagsPresent()) {
            if (request.getTags() == null) {
                throw new InvalidRequestException("Tags must not be null");
            }

            validateTags(request.getTags());
            profile.setTags(copyTags(request.getTags()));
        }

        return toResponse(saveProfile(profile));
    }

    //Returns a paginated response instead of a List
    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = normalize(tag);
        validateLength(normalizedTag, 1, 40, "Tag");

        Pageable pageable = createPageable(page, size);
        Page<OrganizerProfile> result =
                organizerProfileRepository.findDistinctByTag(normalizedTag, pageable);

        return toPageResponse(result);
    }

    //Creates a pageable sorted by generated ID in ascending order
    private Pageable createPageable(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("Invalid pagination parameters");
        }

        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    //Converts the Spring Data Page into the required response DTO
    private OrganizerProfilePageResponse toPageResponse(Page<OrganizerProfile> result) {
        return new OrganizerProfilePageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast()
        );
    }

    //Checks whether an email is already used by another profile
    private void checkDuplicateEmail(String email, Long currentId) {
        organizerProfileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateOrganizerProfileEmailException(
                            "Contact email already exists");
                });
    }

    //Trims strings before saving
    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    //Validates a string's trimmed length
    private void validateLength(String value, int min, int max, String field) {
        if (value == null || value.length() < min || value.length() > max) {
            throw new InvalidRequestException(
                    field + " must contain between " + min + " and " + max + " characters");
        }
    }

    //Validates tags before saving
    private void validateTags(Set<String> tags) {
        if (tags.size() > 10) {
            throw new InvalidRequestException("Maximum 10 tags are allowed");
        }

        for (String tag : tags) {
            String normalized = normalize(tag);
            validateLength(normalized, 1, 40, "Tag");
        }
    }

    private OrganizerProfile saveProfile(OrganizerProfile profile) {
        try {
            return organizerProfileRepository.save(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateOrganizerProfileEmailException("Contact email already exists");
        }
    }

    private OrganizerProfile getProfileOrThrow(Long id) {
        return organizerProfileRepository.findById(id)
                .orElseThrow(() ->
                        new OrganizerProfileNotFoundException("Organizer profile not found"));
    }

    //Normalizes tags before copying them
    private Set<String> copyTags(Set<String> tags) {
        Set<String> result = new HashSet<>();

        if (tags != null) {
            for (String tag : tags) {
                result.add(normalize(tag));
            }
        }

        return result;
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        Set<String> tags = profile.getTags() == null
                ? Set.of()
                : new HashSet<>(profile.getTags());

        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getContactEmail(),
                profile.getMission(),
                tags
        );
    }
}