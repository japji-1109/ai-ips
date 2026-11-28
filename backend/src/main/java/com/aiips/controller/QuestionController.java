package com.aiips.controller;

import com.aiips.dto.InterviewQuestionDto;
import com.aiips.dto.request.CreateQuestionRequest;
import com.aiips.dto.response.ApiResponse;
import com.aiips.security.CurrentUser;
import com.aiips.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for interview questions.
 */
@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@Tag(name = "Questions", description = "Browse and manage interview questions")
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get questions for a category")
    public ResponseEntity<ApiResponse<List<InterviewQuestionDto>>> getQuestionsByCategory(
            @PathVariable String categoryId) {
        return ResponseEntity.ok(ApiResponse.success(questionService.getQuestionsByCategory(categoryId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get question by ID")
    public ResponseEntity<ApiResponse<InterviewQuestionDto>> getQuestionById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(questionService.getQuestionById(id)));
    }

    @PostMapping
    @Operation(summary = "Create a new interview question (Admin only)")
    public ResponseEntity<ApiResponse<InterviewQuestionDto>> createQuestion(
            @Valid @RequestBody CreateQuestionRequest request) {
        CurrentUser.requireAdmin();
        InterviewQuestionDto created = questionService.createQuestion(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Question created", created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an interview question (Admin only)")
    public ResponseEntity<ApiResponse<InterviewQuestionDto>> updateQuestion(
            @PathVariable String id,
            @RequestBody Map<String, Object> updates) {
        CurrentUser.requireAdmin();
        return ResponseEntity.ok(ApiResponse.success("Question updated", questionService.updateQuestion(id, updates)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an interview question (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(@PathVariable String id) {
        CurrentUser.requireAdmin();
        questionService.deleteQuestion(id);
        return ResponseEntity.ok(ApiResponse.success("Question deleted", null));
    }
}
