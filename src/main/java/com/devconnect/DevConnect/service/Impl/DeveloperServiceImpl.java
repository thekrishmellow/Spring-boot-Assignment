package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperListResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.exception.DuplicateResourceException;
import com.devconnect.DevConnect.service.exception.InvalidRequestException;
import com.devconnect.DevConnect.service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperListResponseDTO getAllDevelopers() {
        List<DeveloperResponseDTO> responses = developerRepository.findAllWithSkills()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
        return new DeveloperListResponseDTO(responses);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperListResponseDTO getDevelopersBySkill(String skill) {
        String normalizedSkill = SkillResolver.requireNonBlank(skill, "skill");
        List<DeveloperResponseDTO> responses = developerRepository.findDevelopersBySkill(normalizedSkill)
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
        return new DeveloperListResponseDTO(responses);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidRequestException("Request body is required");
        }

        String name = SkillResolver.requireNonBlank(requestDTO.getName(), "name");
        String email = SkillResolver.requireNonBlank(requestDTO.getEmail(), "email");
        String phoneNumber = SkillResolver.requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber");
        String bio = SkillResolver.requireNonBlank(requestDTO.getBio(), "bio");
        String linkedInUrl = SkillResolver.normalizeOptional(requestDTO.getLinkedInUrl());
        String githubUrl = SkillResolver.normalizeOptional(requestDTO.getGitHubUrl());
        validateYearsOfExperience(requestDTO.getYearsOfExperience());

        ensureUniqueFields(email, phoneNumber, linkedInUrl, githubUrl, null);

        Developer newDeveloper = new Developer();
        newDeveloper.setName(name);
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phoneNumber);
        newDeveloper.setBio(bio);
        newDeveloper.setCity(SkillResolver.normalizeOptional(requestDTO.getCity()));
        newDeveloper.setLinkedInURL(linkedInUrl);
        newDeveloper.setGithubInURL(githubUrl);
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());
        newDeveloper.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidRequestException("Request body is required");
        }

        Developer existing = findDeveloperOrThrow(developerId);

        String name = SkillResolver.requireNonBlank(requestDTO.getName(), "name");
        String email = SkillResolver.requireNonBlank(requestDTO.getEmail(), "email");
        String phoneNumber = SkillResolver.requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber");
        String bio = SkillResolver.requireNonBlank(requestDTO.getBio(), "bio");
        String linkedInUrl = SkillResolver.normalizeOptional(requestDTO.getLinkedInUrl());
        String githubUrl = SkillResolver.normalizeOptional(requestDTO.getGitHubUrl());
        validateYearsOfExperience(requestDTO.getYearsOfExperience());

        ensureUniqueFields(email, phoneNumber, linkedInUrl, githubUrl, developerId);

        existing.setName(name);
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(bio);
        existing.setCity(SkillResolver.normalizeOptional(requestDTO.getCity()));
        existing.setLinkedInURL(linkedInUrl);
        existing.setGithubInURL(githubUrl);
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new InvalidRequestException("Request body is required");
        }

        Developer existing = findDeveloperOrThrow(developerId);

        String nextName = requestDTO.getName() != null
                ? SkillResolver.requireNonBlank(requestDTO.getName(), "name")
                : existing.getName();
        String nextEmail = requestDTO.getEmail() != null
                ? SkillResolver.requireNonBlank(requestDTO.getEmail(), "email")
                : existing.getEmail();
        String nextPhone = requestDTO.getPhoneNumber() != null
                ? SkillResolver.requireNonBlank(requestDTO.getPhoneNumber(), "phoneNumber")
                : existing.getPhoneNumber();
        String nextBio = requestDTO.getBio() != null
                ? SkillResolver.requireNonBlank(requestDTO.getBio(), "bio")
                : existing.getBio();
        String nextCity = requestDTO.getCity() != null
                ? SkillResolver.normalizeOptional(requestDTO.getCity())
                : existing.getCity();
        String nextLinkedIn = requestDTO.getLinkedInUrl() != null
                ? SkillResolver.normalizeOptional(requestDTO.getLinkedInUrl())
                : existing.getLinkedInURL();
        String nextGithub = requestDTO.getGitHubUrl() != null
                ? SkillResolver.normalizeOptional(requestDTO.getGitHubUrl())
                : existing.getGithubInURL();
        Double nextYoe = requestDTO.getYearsOfExperience() != null
                ? requestDTO.getYearsOfExperience()
                : existing.getYearsOfExperience();
        validateYearsOfExperience(nextYoe);

        ensureUniqueFields(
                requestDTO.getEmail() != null ? nextEmail : null,
                requestDTO.getPhoneNumber() != null ? nextPhone : null,
                requestDTO.getLinkedInUrl() != null ? nextLinkedIn : null,
                requestDTO.getGitHubUrl() != null ? nextGithub : null,
                developerId
        );

        existing.setName(nextName);
        existing.setEmail(nextEmail);
        existing.setPhoneNumber(nextPhone);
        existing.setBio(nextBio);
        existing.setCity(nextCity);
        existing.setLinkedInURL(nextLinkedIn);
        existing.setGithubInURL(nextGithub);
        existing.setYearsOfExperience(nextYoe);

        if (requestDTO.getSkills() != null) {
            existing.setSkills(skillResolver.resolveSkills(requestDTO.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findByIdWithSkills(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
    }

    private void validateYearsOfExperience(Double yearsOfExperience) {
        if (yearsOfExperience != null && (yearsOfExperience < 0 || yearsOfExperience > 60)) {
            throw new InvalidRequestException("yearsOfExperience must be between 0 and 60");
        }
    }

    private void ensureUniqueFields(
            String email,
            String phoneNumber,
            String linkedInUrl,
            String githubUrl,
            Long excludeId
    ) {
        if (email != null) {
            boolean emailExists = excludeId == null
                    ? developerRepository.existsByEmailIgnoreCase(email)
                    : developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, excludeId);
            if (emailExists) {
                throw new DuplicateResourceException("A developer with this email already exists");
            }
        }

        if (phoneNumber != null) {
            boolean phoneExists = excludeId == null
                    ? developerRepository.existsByPhoneNumber(phoneNumber)
                    : developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, excludeId);
            if (phoneExists) {
                throw new DuplicateResourceException("A developer with this phone number already exists");
            }
        }

        if (linkedInUrl != null) {
            boolean linkedInExists = excludeId == null
                    ? developerRepository.existsByLinkedInURL(linkedInUrl)
                    : developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInUrl, excludeId);
            if (linkedInExists) {
                throw new DuplicateResourceException("A developer with this LinkedIn URL already exists");
            }
        }

        if (githubUrl != null) {
            boolean githubExists = excludeId == null
                    ? developerRepository.existsByGithubInURL(githubUrl)
                    : developerRepository.existsByGithubInURLAndDeveloperIdNot(githubUrl, excludeId);
            if (githubExists) {
                throw new DuplicateResourceException("A developer with this GitHub URL already exists");
            }
        }
    }
}
