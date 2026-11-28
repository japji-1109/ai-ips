package com.aiips.controller;

import com.aiips.dto.AnswerDto;
import com.aiips.dto.FeedbackDto;
import com.aiips.dto.InterviewSessionDto;
import com.aiips.dto.request.StartSessionRequest;
import com.aiips.dto.response.ApiResponse;
import com.aiips.security.CurrentUser;
import com.aiips.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for managing mock interview sessions.
 */
@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
@Tag(name = "Interviews", description = "Start, track, complete, and review interview sessions")
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping("/start")
    @Operation(summary = "Start a new interview session")
    public ResponseEntity<ApiResponse<InterviewSessionDto>> startSession(
            @Valid @RequestBody StartSessionRequest request) {
        String uid = CurrentUser.getCurrentUid();
        InterviewSessionDto session = interviewService.startSession(uid, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Interview session started", session));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get interview session by ID")
    public ResponseEntity<ApiResponse<InterviewSessionDto>> getSession(@PathVariable String id) {
        InterviewSessionDto session = interviewService.getSession(
                id, CurrentUser.getCurrentUid(), CurrentUser.isAdmin());
        return ResponseEntity.ok(ApiResponse.success(session));
    }

    @GetMapping
    @Operation(summary = "List current user's interview sessions (paginated)")
    public ResponseEntity<ApiResponse<List<InterviewSessionDto>>> getUserSessions(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String startAfter) {
        String uid = CurrentUser.getCurrentUid();
        return ResponseEntity.ok(ApiResponse.success(interviewService.getUserSessions(uid, limit, startAfter)));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Complete an interview session and calculate overall score")
    public ResponseEntity<ApiResponse<InterviewSessionDto>> completeSession(@PathVariable String id) {
        String uid = CurrentUser.getCurrentUid();
        return ResponseEntity.ok(ApiResponse.success("Interview session completed",
                interviewService.completeSession(id, uid)));
    }

    @PostMapping("/{id}/abandon")
    @Operation(summary = "Abandon an in-progress interview session")
    public ResponseEntity<ApiResponse<InterviewSessionDto>> abandonSession(@PathVariable String id) {
        String uid = CurrentUser.getCurrentUid();
        return ResponseEntity.ok(ApiResponse.success("Interview session abandoned",
                interviewService.abandonSession(id, uid)));
    }

    @GetMapping("/{id}/answers")
    @Operation(summary = "Get all answers for an interview session")
    public ResponseEntity<ApiResponse<List<AnswerDto>>> getSessionAnswers(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(
                interviewService.getSessionAnswers(id, CurrentUser.getCurrentUid(), CurrentUser.isAdmin())));
    }

    @GetMapping("/{id}/feedback")
    @Operation(summary = "Get all feedback for an interview session")
    public ResponseEntity<ApiResponse<List<FeedbackDto>>> getSessionFeedback(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(
                interviewService.getSessionFeedback(id, CurrentUser.getCurrentUid(), CurrentUser.isAdmin())));
    }
}
