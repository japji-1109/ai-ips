package com.aiips.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewSessionDto {
    private String id;
    private String userId;
    private String categoryId;
    private String categoryName;
    private String status; // "in_progress", "completed", "abandoned"
    private String startedAt;
    private String completedAt;
    private int totalQuestions;
    private int answeredQuestions;
    private double overallScore;
    private long duration; // seconds
}
