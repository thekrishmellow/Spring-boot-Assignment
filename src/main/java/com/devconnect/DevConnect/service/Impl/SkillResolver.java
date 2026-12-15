package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.exception.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared service-layer helper for resolving skill names to persisted Skill entities
 * and normalizing text inputs across Developer and Project modules.
 */
@Component
public class SkillResolver {

    private static final String DEFAULT_SKILL_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String rawName : skillNames) {
            if (rawName == null) {
                continue;
            }
            String trimmed = rawName.trim();
            if (!trimmed.isEmpty()) {
                uniqueNames.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            }
        }

        List<Skill> resolved = new ArrayList<>();
        for (String normalizedName : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(normalizedName)
                    .orElseGet(() -> skillRepository.save(new Skill(normalizedName, DEFAULT_SKILL_CATEGORY)));
            resolved.add(skill);
        }
        return resolved;
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidRequestException(fieldName + " is required and must not be blank");
        }
        return value.trim();
    }

    public static String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
