package com.aiips.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionCategoryDto {
    private String id;
    private String name;
    private String description;
    private String icon;
    private int questionCount;
    private String difficulty;
    private String createdAt;
}
