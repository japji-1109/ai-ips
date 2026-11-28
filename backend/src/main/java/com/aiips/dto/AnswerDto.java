package com.aiips.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerDto {
    private String id;
    private String sessionId;
    private String questionId;
    private String userId;
    private String questionText;
    private String answerText;
    private String audioUrl;
    private String audioPath;
    private long duration;
    private String submittedAt;
}
