
package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore; // NEW: Keeps internal presence flags out of JSON.
import jakarta.validation.constraints.AssertTrue; // NEW: Adds custom validation checks.
import java.util.Set;

public class VolunteerShiftPatchRequest {

    private String title;
    private String description;
    private Set<String> tags;
    private Long ownerId;

    //These flags track whether each field was supplied in the JSON
    private boolean titlePresent = false;
    private boolean descriptionPresent = false;
    private boolean tagsPresent = false;
    private boolean ownerIdPresent = false;

    //Validation for title when it is supplied
    @AssertTrue(message = "Title must be between 2 and 100 characters")
    @JsonIgnore
    public boolean isTitleValid() {
        return !titlePresent || (title != null
                && !title.isBlank()
                && title.trim().length() >= 2
                && title.trim().length() <= 100);
    }
 
    //Validation for description when it is supplied
    @AssertTrue(message = "Meeting details must be between 5 and 1000 characters")
    @JsonIgnore
    public boolean isDescriptionValid() {
        return !descriptionPresent || (description != null
                && !description.isBlank()
                && description.trim().length() >= 5
                && description.trim().length() <= 1000);
    }

    //Validation for tags when they are supplied
    //An empty set is valid because it means clear all tags
    @AssertTrue(message = "Tags must contain at most 10 nonblank values, each 1 to 40 characters")
    @JsonIgnore
    public boolean isTagsValid() {
        if (!tagsPresent) {
            return true;
        }

        if (tags == null || tags.size() > 10) {
            return false;
        }

        return tags.stream().allMatch(tag ->
                tag != null
                && !tag.isBlank()
                && tag.trim().length() <= 40
        );
    }

    //Owner ID must be positive when supplied
    @AssertTrue(message = "Owner ID must be a positive number")
    @JsonIgnore
    public boolean isOwnerIdValid() {
        return !ownerIdPresent || (ownerId != null && ownerId > 0);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titlePresent = true; // NEW: Marks title as supplied, even if null.
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true; // NEW
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
        this.tagsPresent = true; // NEW
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true; // NEW
    }

    // NEW: These methods let the service identify which fields were supplied.
    @JsonIgnore
    public boolean isTitlePresent() {
        return titlePresent;
    }

    @JsonIgnore
    public boolean isDescriptionPresent() {
        return descriptionPresent;
    }

    @JsonIgnore
    public boolean isTagsPresent() {
        return tagsPresent;
    }

    @JsonIgnore
    public boolean isOwnerIdPresent() {
        return ownerIdPresent;
    }
}