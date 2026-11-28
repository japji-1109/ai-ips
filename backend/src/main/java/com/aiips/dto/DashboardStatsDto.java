package com.aiips.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private int totalSessions;
    private int completedSessions;
    private double averageScore;
    private long totalPracticeTime;
    private List<InterviewSessionDto> recentSessions;
    private Map<String, Double> performanceByCategory;
}
