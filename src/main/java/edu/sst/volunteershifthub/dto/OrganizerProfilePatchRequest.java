package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import java.util.Set;

public class OrganizerProfilePatchRequest {

    private String organizationName;

    @Email(message = "Contact email must be valid")
    private String contactEmail;

    private String mission;

    private Set<String> tags;

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }
}
