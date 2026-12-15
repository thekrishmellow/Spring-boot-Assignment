package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectListResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.exception.DuplicateResourceException;
import com.devconnect.DevConnect.service.exception.InvalidRequestException;
import com.devconnect.DevConnect.service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectListResponseDTO getAllProjects() {
        List<ProjectResponseDTO> responses = projectRepository.findAllWithOwnerAndSkills()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
        return new ProjectListResponseDTO(responses);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectListResponseDTO getProjectsBySkill(String skill) {
        String normalizedSkill = SkillResolver.requireNonBlank(skill, "skill");
        List<ProjectResponseDTO> responses = projectRepository.findProjectsBySkill(normalizedSkill)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
        return new ProjectListResponseDTO(responses);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectListResponseDTO getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        List<ProjectResponseDTO> responses = projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
        return new ProjectListResponseDTO(responses);
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidRequestException("Request body is required");
        }

        String title = SkillResolver.requireNonBlank(requestDTO.getTitle(), "title");
        String description = SkillResolver.requireNonBlank(requestDTO.getDescription(), "description");
        if (requestDTO.getOwnerId() == null) {
            throw new InvalidRequestException("ownerId is required");
        }

        Developer owner = findOwnerOrThrow(requestDTO.getOwnerId());
        ensureUniqueOwnerTitle(owner.getDeveloperId(), title, null);

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        project.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidRequestException("Request body is required");
        }

        Project existing = findProjectOrThrow(projectId);

        String title = SkillResolver.requireNonBlank(requestDTO.getTitle(), "title");
        String description = SkillResolver.requireNonBlank(requestDTO.getDescription(), "description");
        if (requestDTO.getStatus() == null) {
            throw new InvalidRequestException("status is required for full update");
        }
        if (requestDTO.getOwnerId() == null) {
            throw new InvalidRequestException("ownerId is required for full update");
        }

        Developer owner = findOwnerOrThrow(requestDTO.getOwnerId());
        ensureUniqueOwnerTitle(owner.getDeveloperId(), title, projectId);

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setStatus(requestDTO.getStatus());
        existing.setOwner(owner);
        existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidRequestException("Request body is required");
        }

        Project existing = findProjectOrThrow(projectId);

        String nextTitle = requestDTO.getTitle() != null
                ? SkillResolver.requireNonBlank(requestDTO.getTitle(), "title")
                : existing.getTitle();
        String nextDescription = requestDTO.getDescription() != null
                ? SkillResolver.requireNonBlank(requestDTO.getDescription(), "description")
                : existing.getDescription();
        ProjectStatus nextStatus = requestDTO.getStatus() != null
                ? requestDTO.getStatus()
                : existing.getStatus();
        Developer nextOwner = requestDTO.getOwnerId() != null
                ? findOwnerOrThrow(requestDTO.getOwnerId())
                : existing.getOwner();

        ensureUniqueOwnerTitle(nextOwner.getDeveloperId(), nextTitle, projectId);

        existing.setTitle(nextTitle);
        existing.setDescription(nextDescription);
        existing.setStatus(nextStatus);
        existing.setOwner(nextOwner);

        if (requestDTO.getSkills() != null) {
            existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));
        }

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findByIdWithOwnerAndSkills(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private Developer findOwnerOrThrow(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner developer not found with id: " + ownerId));
    }

    private void ensureUniqueOwnerTitle(Long ownerId, String title, Long excludeProjectId) {
        boolean exists = excludeProjectId == null
                ? projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(ownerId, title)
                : projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(
                        ownerId, title, excludeProjectId);
        if (exists) {
            throw new DuplicateResourceException("Owner already has a project with title: " + title);
        }
    }
}
