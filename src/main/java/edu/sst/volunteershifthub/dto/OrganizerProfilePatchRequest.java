package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;

import java.util.Set;

public class OrganizerProfilePatchRequest {

    private String organizationName;
    private String contactEmail;
    private String mission;
    private Set<String> tags;

    //Track whether each field was included in the PATCH request
    //This helps distinguish an omitted field from an explicitly supplied null
    private boolean organizationNamePresent;
    private boolean contactEmailPresent;
    private boolean missionPresent;
    private boolean tagsPresent;

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;

        //Mark the field as supplied, even if its value is null
        this.organizationNamePresent = true;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;

        //Track whether contactEmail was supplied
        this.contactEmailPresent = true;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {

        this.mission = mission;
        //Track whether mission was supplied
        this.missionPresent = true;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;

        //An empty array is still considered a supplied field
        this.tagsPresent = true;
    }

    //Presence getters used by the service to decide which fields to update

    public boolean isOrganizationNamePresent() {
        return organizationNamePresent;
    }

    public boolean isContactEmailPresent() {
        return contactEmailPresent;
    }

    public boolean isMissionPresent() {
        return missionPresent;
    }

    public boolean isTagsPresent() {
        return tagsPresent;
    }

    //Validate organization name only when it was supplied
    @AssertTrue(message = "Organization name must be between 2 and 100 characters")
    @JsonIgnore
    public boolean isOrganizationNameValid() {
        return !organizationNamePresent ||
                (organizationName != null &&
                 organizationName.trim().length() >= 2 &&
                 organizationName.trim().length() <= 100);
    }

    //Validate email only when it was supplied
    @AssertTrue(message = "Contact email must be valid and at most 254 characters")
    @JsonIgnore
    public boolean isContactEmailValid() {
        return !contactEmailPresent ||
                (contactEmail != null &&
                 contactEmail.trim().length() <= 254 &&
                 contactEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"));
    }

    //Validate mission only when it was supplied
    @AssertTrue(message = "Mission must be between 5 and 1000 characters")
    @JsonIgnore
    public boolean isMissionValid() {
        return !missionPresent ||
                (mission != null &&
                 mission.trim().length() >= 5 &&
                 mission.trim().length() <= 1000);
    }

    //Validate tags only when they were supplied
    //An empty set is valid and clears all existing tags
    @AssertTrue(message = "Tags cannot be null and must contain at most 10 valid tags")
    @JsonIgnore
    public boolean isTagsValid() {

        if (!tagsPresent) {
            return true;
        }

        if (tags == null || tags.size() > 10) {
            return false;
        }

        return tags.stream().allMatch(tag ->
                tag != null &&
                !tag.isBlank() &&
                tag.trim().length() <= 40
        );
    }
}