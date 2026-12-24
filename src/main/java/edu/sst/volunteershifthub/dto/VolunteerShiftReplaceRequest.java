package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive; //Validates that owner ID is positive
import jakarta.validation.constraints.Size; //Validates field and collection sizes

import java.util.Set;

public class VolunteerShiftReplaceRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters") // NEW
    private String title;

    //Description is required and must contain 5 to 1000 characters.
    @NotBlank(message = "Meeting details are required")
    @Size(min = 5, max = 1000, message = "Meeting details must be between 5 and 1000 characters")
    private String description;

    //Tags are required, with at most 10 entries
    //Each tag must be nonblank and contain 1 to 40 characters
    @NotNull(message = "Tags are required")
    @Size(max = 10, message = "Maximum 10 tags are allowed")
    private Set<@NotBlank @Size(min = 1, max = 40) String> tags;

    @NotNull(message = "Owner ID is required")
    @Positive(message = "Owner ID must be a positive number")
    private Long ownerId;

    //Keep existing getters and setters unchanged

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}