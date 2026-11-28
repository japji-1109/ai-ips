package com.aiips.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackDto {
    private String id;
    private String answerId;
    private String sessionId;
    private String userId;
    private String questionId;
    private double score; // 0-100
    private List<String> strengths;
    private List<String> improvements;
    private String overallComment;
    private String createdAt;
}
