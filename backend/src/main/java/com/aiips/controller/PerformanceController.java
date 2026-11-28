package com.aiips.controller;

import com.aiips.dto.DashboardStatsDto;
import com.aiips.dto.PerformanceRecordDto;
import com.aiips.dto.response.ApiResponse;
import com.aiips.security.CurrentUser;
import com.aiips.service.PerformanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for candidate performance records and dashboard analytics.
 */
@RestController
@RequestMapping("/api/performance")
@RequiredArgsConstructor
@Tag(name = "Performance", description = "Candidate performance analytics and history")
public class PerformanceController {

    private final PerformanceService performanceService;

    @GetMapping
    @Operation(summary = "Get all performance records for the current user")
    public ResponseEntity<ApiResponse<List<PerformanceRecordDto>>> getUserPerformance() {
        String uid = CurrentUser.getCurrentUid();
        return ResponseEntity.ok(ApiResponse.success(performanceService.getUserPerformance(uid)));
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get performance records filtered by category")
    public ResponseEntity<ApiResponse<List<PerformanceRecordDto>>> getPerformanceByCategory(
            @PathVariable String categoryId) {
        String uid = CurrentUser.getCurrentUid();
        return ResponseEntity.ok(ApiResponse.success(
                performanceService.getUserPerformanceByCategory(uid, categoryId)));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get aggregated dashboard statistics for the current user")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getDashboardStats() {
        String uid = CurrentUser.getCurrentUid();
        return ResponseEntity.ok(ApiResponse.success(performanceService.getDashboardStats(uid)));
    }
}
