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
public class CandidateProfileDto {
    private String id;
    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private String education;
    private String experience;
    private List<String> skills;
    private String targetRole;
    private String bio;
    private String avatarUrl;
    private String createdAt;
    private String updatedAt;
}
