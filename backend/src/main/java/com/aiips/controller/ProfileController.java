package com.aiips.controller;

import com.aiips.dto.CandidateProfileDto;
import com.aiips.dto.request.CreateProfileRequest;
import com.aiips.dto.request.UpdateProfileRequest;
import com.aiips.dto.response.ApiResponse;
import com.aiips.security.CurrentUser;
import com.aiips.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for candidate profile management.
 */
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Tag(name = "Candidate Profiles", description = "Create, retrieve, and update candidate profiles")
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping
    @Operation(summary = "Create profile for current user")
    public ResponseEntity<ApiResponse<CandidateProfileDto>> createProfile(
            @Valid @RequestBody CreateProfileRequest request) {
        String uid = CurrentUser.getCurrentUid();
        CandidateProfileDto created = profileService.createProfile(uid, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Profile created", created));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user's profile")
    public ResponseEntity<ApiResponse<CandidateProfileDto>> getMyProfile() {
        String uid = CurrentUser.getCurrentUid();
        return ResponseEntity.ok(ApiResponse.success(profileService.getProfileByUserId(uid)));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user's profile")
    public ResponseEntity<ApiResponse<CandidateProfileDto>> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request) {
        String uid = CurrentUser.getCurrentUid();
        CandidateProfileDto updated = profileService.updateProfile(uid, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated", updated));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get profile by user ID (owner or admin)")
    public ResponseEntity<ApiResponse<CandidateProfileDto>> getProfileByUserId(@PathVariable String userId) {
        CurrentUser.requireOwnerOrAdmin(userId);
        return ResponseEntity.ok(ApiResponse.success(profileService.getProfileByUserId(userId)));
    }
}
