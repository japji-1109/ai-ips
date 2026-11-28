package com.aiips.dto.request;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    private String fullName;

    @Email(message = "Email must be valid")
    private String email;

    private String phone;
    private String education;
    private String experience;
    private List<String> skills;
    private String targetRole;
    private String bio;
}
