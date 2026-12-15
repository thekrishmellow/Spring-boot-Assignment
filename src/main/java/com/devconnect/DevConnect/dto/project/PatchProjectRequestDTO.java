package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Request DTO for partial update of a Project (PATCH /api/v1/projects/{id}).
 * Omitted fields and explicit JSON null values leave the existing persisted value unchanged.
 */
public class PatchProjectRequestDTO {

    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private List<String> skills;

    public PatchProjectRequestDTO() {
    }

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

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}
