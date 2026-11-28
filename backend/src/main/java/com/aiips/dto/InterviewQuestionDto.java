package com.aiips.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewQuestionDto {
    private String id;
    private String categoryId;
    private String text;
    private String difficulty; // "easy", "medium", "hard"
    private String expectedAnswer;
    private String tips;
    private int timeLimit; // seconds
    private int order;
    private String createdAt;
}
