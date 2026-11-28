package com.aiips.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateQuestionRequest {

    @NotBlank(message = "Category ID is required")
    private String categoryId;

    @NotBlank(message = "Question text is required")
    private String text;

    @NotBlank(message = "Difficulty is required")
    private String difficulty;

    private String expectedAnswer;
    private String tips;
    private int timeLimit;
    private int order;
}
