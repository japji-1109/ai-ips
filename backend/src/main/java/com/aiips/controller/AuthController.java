package com.aiips.controller;

import com.aiips.dto.UserDto;
import com.aiips.dto.response.ApiResponse;
import com.aiips.dto.response.AuthResponse;
import com.aiips.security.CurrentUser;
import com.aiips.security.FirebaseUserDetails;
import com.aiips.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for user registration, Firebase token synchronization, and identity lookup.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Firebase authentication sync and user registration")
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    @Operation(summary = "Register a new candidate user in Firestore")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserDto user = userService.registerUser(request.getUid(), request.getEmail(), request.getDisplayName());
        AuthResponse response = AuthResponse.builder()
                .uid(user.getUid())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .role(user.getRole())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/sync")
    @Operation(summary = "Sync authenticated Firebase user with Firestore")
    public ResponseEntity<ApiResponse<UserDto>> syncUser(@RequestBody(required = false) SyncRequest request) {
        FirebaseUserDetails current = CurrentUser.getCurrentUser();
        String displayName = (request != null && request.getDisplayName() != null && !request.getDisplayName().isBlank())
                ? request.getDisplayName()
                : current.getName();
        UserDto user = userService.syncUser(current.getUid(), current.getEmail(), displayName);
        return ResponseEntity.ok(ApiResponse.success("User synced", user));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the currently authenticated user profile")
    public ResponseEntity<ApiResponse<UserDto>> me() {
        FirebaseUserDetails current = CurrentUser.getCurrentUser();
        UserDto user = userService.syncUser(current.getUid(), current.getEmail(), current.getName());
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @Data
    public static class RegisterRequest {
        @NotBlank(message = "UID is required")
        private String uid;
        @NotBlank(message = "Email is required")
        @Email(message = "Valid email is required")
        private String email;
        private String displayName;
    }

    @Data
    public static class SyncRequest {
        private String displayName;
    }
}
