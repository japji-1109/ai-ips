package com.aiips.controller;

import com.aiips.dto.FeedbackDto;
import com.aiips.dto.response.ApiResponse;
import com.aiips.security.CurrentUser;
import com.aiips.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for retrieving AI evaluation feedback.
 */
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@Tag(name = "Feedback", description = "Retrieve AI feedback and scores for interview answers")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping("/{id}")
    @Operation(summary = "Get feedback by ID")
    public ResponseEntity<ApiResponse<FeedbackDto>> getFeedback(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(
                feedbackService.getFeedback(id, CurrentUser.getCurrentUid(), CurrentUser.isAdmin())));
    }

    @GetMapping("/answer/{answerId}")
    @Operation(summary = "Get feedback for a specific answer")
    public ResponseEntity<ApiResponse<FeedbackDto>> getFeedbackByAnswer(@PathVariable String answerId) {
        return ResponseEntity.ok(ApiResponse.success(
                feedbackService.getFeedbackByAnswer(answerId, CurrentUser.getCurrentUid(), CurrentUser.isAdmin())));
    }

    @GetMapping("/session/{sessionId}")
    @Operation(summary = "Get all feedback for an interview session")
    public ResponseEntity<ApiResponse<List<FeedbackDto>>> getFeedbackBySession(@PathVariable String sessionId) {
        return ResponseEntity.ok(ApiResponse.success(
                feedbackService.getFeedbackBySession(sessionId, CurrentUser.getCurrentUid(), CurrentUser.isAdmin())));
    }
}
