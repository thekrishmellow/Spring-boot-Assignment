package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Response DTO wrapping a collection of ProjectResponseDTO objects with result count.
 */
public class ProjectListResponseDTO {

    private int count;
    private List<ProjectResponseDTO> projects;

    public ProjectListResponseDTO() {
    }

    public ProjectListResponseDTO(List<ProjectResponseDTO> projects) {
        this.projects = projects;
        this.count = projects == null ? 0 : projects.size();
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<ProjectResponseDTO> getProjects() {
        return projects;
    }

    public void setProjects(List<ProjectResponseDTO> projects) {
        this.projects = projects;
        this.count = projects == null ? 0 : projects.size();
    }
}
