package com.aiips.controller;

import com.aiips.dto.AnswerDto;
import com.aiips.dto.request.SubmitAnswerRequest;
import com.aiips.dto.response.ApiResponse;
import com.aiips.security.CurrentUser;
import com.aiips.service.AnswerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for submitting and retrieving interview answers.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Answers", description = "Submit and retrieve interview answers")
public class AnswerController {

    private final AnswerService answerService;

    @PostMapping("/interviews/{sessionId}/answers")
    @Operation(summary = "Submit an answer for a question in an active interview session")
    public ResponseEntity<ApiResponse<AnswerDto>> submitAnswer(
            @PathVariable String sessionId,
            @Valid @RequestBody SubmitAnswerRequest request) {
        String uid = CurrentUser.getCurrentUid();
        AnswerDto saved = answerService.submitAnswer(uid, sessionId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Answer submitted and evaluated", saved));
    }

    @GetMapping("/answers/{id}")
    @Operation(summary = "Get an answer by ID")
    public ResponseEntity<ApiResponse<AnswerDto>> getAnswer(@PathVariable String id) {
        AnswerDto answer = answerService.getAnswer(id, CurrentUser.getCurrentUid(), CurrentUser.isAdmin());
        return ResponseEntity.ok(ApiResponse.success(answer));
    }
}
