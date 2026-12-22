package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository organizerProfileRepository;

    public OrganizerProfileService(OrganizerProfileRepository organizerProfileRepository) {
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        if (organizerProfileRepository.findByEmailIgnoreCase(request.getContactEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
        }

        OrganizerProfile profile = new OrganizerProfile();
        profile.setOrganizationName(request.getOrganizationName());
        profile.setContactEmail(request.getContactEmail());
        profile.setMission(request.getMission());
        profile.setTags(copyTags(request.getTags()));

        OrganizerProfile saved = organizerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return organizerProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        OrganizerProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile profile = getProfileOrThrow(id);

        organizerProfileRepository.findByEmailIgnoreCase(request.getContactEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
                });

        profile.setOrganizationName(request.getOrganizationName());
        profile.setContactEmail(request.getContactEmail());
        profile.setMission(request.getMission());
        profile.setTags(copyTags(request.getTags()));

        OrganizerProfile saved = organizerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile profile = getProfileOrThrow(id);

        if (request.getOrganizationName() != null) {
            if (request.getOrganizationName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Organization name must not be blank");
            }
            profile.setOrganizationName(request.getOrganizationName());
        }

        if (request.getContactEmail() != null) {
            if (request.getContactEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Contact email must not be blank");
            }
            organizerProfileRepository.findByEmailIgnoreCase(request.getContactEmail())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
                    });
            profile.setContactEmail(request.getContactEmail());
        }

        if (request.getMission() != null) {
            profile.setMission(request.getMission());
        }

        if (request.getTags() != null) {
            profile.setTags(copyTags(request.getTags()));
        }

        OrganizerProfile saved = organizerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return organizerProfileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private OrganizerProfile getProfileOrThrow(Long id) {
        return organizerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organizer profile not found"));
    }

    private Set<String> copyTags(Set<String> tags) {
        return tags == null ? new HashSet<>() : new HashSet<>(tags);
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        Set<String> tags = profile.getTags() == null ? Set.of() : new HashSet<>(profile.getTags());
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getContactEmail(),
                profile.getMission(),
                tags
        );
    }
}
