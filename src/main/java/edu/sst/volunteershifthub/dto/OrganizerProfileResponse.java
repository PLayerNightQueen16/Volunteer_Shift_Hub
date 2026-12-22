package edu.sst.volunteershifthub.dto;

import java.util.Set;

public class OrganizerProfileResponse {

    private Long id;
    private String organizationName;
    private String contactEmail;
    private String mission;
    private Set<String> tags;

    public OrganizerProfileResponse() {
    }

    public OrganizerProfileResponse(Long id, String organizationName, String contactEmail, String mission, Set<String> tags) {
        this.id = id;
        this.organizationName = organizationName;
        this.contactEmail = contactEmail;
        this.mission = mission;
        this.tags = tags;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
