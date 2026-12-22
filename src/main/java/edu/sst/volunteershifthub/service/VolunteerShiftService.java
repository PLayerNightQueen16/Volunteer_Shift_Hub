package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());

        VolunteerShift shift = new VolunteerShift();
        shift.setTitle(request.getTitle());
        shift.setDescription(request.getDescription());
        shift.setTags(copyTags(request.getTags()));
        shift.setOwner(owner);

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return volunteerShiftRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        VolunteerShift shift = getShiftOrThrow(id);
        return toResponse(shift);
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift shift = getShiftOrThrow(id);
        OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());

        shift.setTitle(request.getTitle());
        shift.setDescription(request.getDescription());
        shift.setTags(copyTags(request.getTags()));
        shift.setOwner(owner);

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift shift = getShiftOrThrow(id);

        if (request.getTitle() != null) {
            if (request.getTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title must not be blank");
            }
            shift.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            shift.setDescription(request.getDescription());
        }

        if (request.getTags() != null) {
            shift.setTags(copyTags(request.getTags()));
        }

        if (request.getOwnerId() != null) {
            OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());
            shift.setOwner(owner);
        }

        VolunteerShift saved = volunteerShiftRepository.save(shift);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return volunteerShiftRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        getOwnerOrThrow(ownerId);
        return volunteerShiftRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private VolunteerShift getShiftOrThrow(Long id) {
        return volunteerShiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Volunteer shift not found"));
    }

    private OrganizerProfile getOwnerOrThrow(Long ownerId) {
        return organizerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organizer profile not found"));
    }

    private Set<String> copyTags(Set<String> tags) {
        return tags == null ? new HashSet<>() : new HashSet<>(tags);
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        Set<String> tags = shift.getTags() == null ? Set.of() : new HashSet<>(shift.getTags());
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                tags,
                shift.getOwner().getId()
        );
    }
}
