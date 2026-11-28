package com.aiips.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceRecordDto {
    private String id;
    private String userId;
    private String sessionId;
    private String categoryId;
    private String categoryName;
    private double score;
    private int totalQuestions;
    private int answeredQuestions;
    private String date;
    private long duration;
}
