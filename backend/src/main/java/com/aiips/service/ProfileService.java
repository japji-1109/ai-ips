package com.aiips.service;

import com.aiips.dto.CandidateProfileDto;
import com.aiips.dto.request.CreateProfileRequest;
import com.aiips.dto.request.UpdateProfileRequest;
import com.aiips.exception.DuplicateResourceException;
import com.aiips.exception.ResourceNotFoundException;
import com.aiips.repository.CandidateProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for creating, retrieving, and updating candidate profiles.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final CandidateProfileRepository profileRepository;

    /**
     * Creates a new candidate profile for the given user.
     */
    public CandidateProfileDto createProfile(String userId, CreateProfileRequest request) {
        if (profileRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Profile already exists for user: " + userId);
        }

        String now = Instant.now().toString();
        CandidateProfileDto profile = CandidateProfileDto.builder()
                .userId(userId)
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .education(request.getEducation())
                .experience(request.getExperience())
                .skills(request.getSkills())
                .targetRole(request.getTargetRole())
                .bio(request.getBio())
                .createdAt(now)
                .updatedAt(now)
                .build();

        CandidateProfileDto saved = profileRepository.save(profile);
        log.info("Created candidate profile '{}' for user '{}'", saved.getId(), userId);
        return saved;
    }

    public CandidateProfileDto getProfileByUserId(String userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user: " + userId));
    }

    /**
     * Updates non-null fields of the candidate profile owned by {@code userId}.
     */
    public CandidateProfileDto updateProfile(String userId, UpdateProfileRequest request) {
        CandidateProfileDto existing = getProfileByUserId(userId);

        Map<String, Object> updates = new HashMap<>();
        if (request.getFullName() != null) {
            updates.put("fullName", request.getFullName());
        }
        if (request.getEmail() != null) {
            updates.put("email", request.getEmail());
        }
        if (request.getPhone() != null) {
            updates.put("phone", request.getPhone());
        }
        if (request.getEducation() != null) {
            updates.put("education", request.getEducation());
        }
        if (request.getExperience() != null) {
            updates.put("experience", request.getExperience());
        }
        if (request.getSkills() != null) {
            updates.put("skills", request.getSkills());
        }
        if (request.getTargetRole() != null) {
            updates.put("targetRole", request.getTargetRole());
        }
        if (request.getBio() != null) {
            updates.put("bio", request.getBio());
        }
        updates.put("updatedAt", Instant.now().toString());

        profileRepository.update(existing.getId(), updates);
        log.info("Updated candidate profile '{}' for user '{}'", existing.getId(), userId);
        return getProfileById(existing.getId());
    }

    public CandidateProfileDto getProfileById(String id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with ID: " + id));
    }
}
