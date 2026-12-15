package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO representing a Project at the API boundary.
 */
public class ProjectResponseDTO {

    private Long id;
    private String title;
    private String description;
    private ProjectStatus status;
    private DeveloperSummaryDTO owner;
    private List<String> skills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {
    }

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.title = project.getTitle();
        response.description = project.getDescription();
        response.status = project.getStatus();
        response.owner = DeveloperSummaryDTO.from(project.getOwner());
        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();

        if (project.getSkills() != null) {
            response.skills = project.getSkills()
                    .stream()
                    .map(Skill::getName)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        } else {
            response.skills = List.of();
        }
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDTO owner) {
        this.owner = owner;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
