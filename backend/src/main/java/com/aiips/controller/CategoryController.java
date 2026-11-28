package com.aiips.controller;

import com.aiips.dto.QuestionCategoryDto;
import com.aiips.dto.request.CreateCategoryRequest;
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
 * REST endpoints for interview question categories.
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Browse and manage interview question categories")
public class CategoryController {

    private final QuestionService questionService;

    @GetMapping
    @Operation(summary = "List all question categories")
    public ResponseEntity<ApiResponse<List<QuestionCategoryDto>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success(questionService.getAllCategories()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiResponse<QuestionCategoryDto>> getCategoryById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(questionService.getCategoryById(id)));
    }

    @PostMapping
    @Operation(summary = "Create a new category (Admin only)")
    public ResponseEntity<ApiResponse<QuestionCategoryDto>> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {
        CurrentUser.requireAdmin();
        QuestionCategoryDto created = questionService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created", created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a category (Admin only)")
    public ResponseEntity<ApiResponse<QuestionCategoryDto>> updateCategory(
            @PathVariable String id,
            @RequestBody Map<String, Object> updates) {
        CurrentUser.requireAdmin();
        return ResponseEntity.ok(ApiResponse.success("Category updated", questionService.updateCategory(id, updates)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a category (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable String id) {
        CurrentUser.requireAdmin();
        questionService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted", null));
    }
}
