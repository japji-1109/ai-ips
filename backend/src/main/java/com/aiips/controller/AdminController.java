package com.aiips.controller;

import com.aiips.dto.InterviewSessionDto;
import com.aiips.dto.UserDto;
import com.aiips.dto.response.ApiResponse;
import com.aiips.security.CurrentUser;
import com.aiips.service.InterviewService;
import com.aiips.service.QuestionService;
import com.aiips.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Administrative REST endpoints for managing users, roles, and platform statistics.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Administrator user, session, and platform management")
public class AdminController {

    private final UserService userService;
    private final InterviewService interviewService;
    private final QuestionService questionService;

    @GetMapping("/users")
    @Operation(summary = "List all registered users (Admin only)")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        CurrentUser.requireAdmin();
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers()));
    }

    @GetMapping("/sessions")
    @Operation(summary = "List all interview sessions across candidates (Admin only)")
    public ResponseEntity<ApiResponse<List<InterviewSessionDto>>> getAllSessions() {
        CurrentUser.requireAdmin();
        return ResponseEntity.ok(ApiResponse.success(interviewService.getAllSessions()));
    }

    @PutMapping("/users/{uid}/role")
    @Operation(summary = "Update a user's role and Firebase custom claims (Admin only)")
    public ResponseEntity<ApiResponse<UserDto>> updateUserRole(
            @PathVariable String uid,
            @Valid @RequestBody UpdateRoleRequest request) {
        CurrentUser.requireAdmin();
        UserDto updated = userService.updateUserRole(uid, request.getRole());
        return ResponseEntity.ok(ApiResponse.success("User role updated", updated));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get platform-wide admin statistics (Admin only)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminStats() {
        CurrentUser.requireAdmin();
        List<UserDto> users = userService.getAllUsers();
        List<InterviewSessionDto> sessions = interviewService.getAllSessions();
        int totalCategories = questionService.getAllCategories().size();

        long completedSessions = sessions.stream()
                .filter(s -> "completed".equalsIgnoreCase(s.getStatus()))
                .count();

        double averageScore = sessions.stream()
                .filter(s -> "completed".equalsIgnoreCase(s.getStatus()))
                .mapToDouble(InterviewSessionDto::getOverallScore)
                .average()
                .orElse(0.0);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", users.size());
        stats.put("totalSessions", sessions.size());
        stats.put("completedSessions", completedSessions);
        stats.put("totalCategories", totalCategories);
        stats.put("averageScore", Math.round(averageScore * 100.0) / 100.0);

        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @Data
    public static class UpdateRoleRequest {
        @NotBlank(message = "Role is required")
        private String role;
    }
}
