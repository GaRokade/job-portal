package com.jobportal.dto;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CandidateProfileRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must be at most 100 characters")
        String fullName,

        @Pattern(regexp = "^[6-9]\\d{9}$", message = "Phone must be a valid 10-digit mobile number")
        String phone,

        @Size(max = 150, message = "Headline must be at most 150 characters")
        String headline,

        @Size(max = 3000, message = "Summary must be at most 3000 characters")
        String summary,

        @Size(max = 150, message = "Location must be at most 150 characters")
        String location,

        @PositiveOrZero(message = "Experience cannot be negative")
        @Max(value = 50, message = "Experience cannot exceed 50 years")
        Integer totalExperienceYears,

        @Size(max = 150, message = "Current company must be at most 150 characters")
        String currentCompany,

        @PositiveOrZero(message = "Expected salary cannot be negative")
        BigDecimal expectedSalary,

        @Pattern(regexp = "^(https://)?([a-z]{2,3}\\.)?linkedin\\.com/.*$",
                 message = "LinkedIn URL must be a linkedin.com link")
        @Size(max = 255, message = "LinkedIn URL must be at most 255 characters")
        String linkedinUrl,

        @Size(max = 30, message = "You can add at most 30 skills")
        Set<@NotBlank(message = "Skill names cannot be blank") String> skills) {
}