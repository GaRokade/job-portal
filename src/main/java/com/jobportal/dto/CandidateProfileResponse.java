package com.jobportal.dto;

import java.math.BigDecimal;
import java.util.Set;

public record CandidateProfileResponse(
        Long userId,
        String fullName,
        String email,
        String phone,
        String headline,
        String summary,
        String location,
        Integer totalExperienceYears,
        String currentCompany,
        BigDecimal expectedSalary,
        String linkedinUrl,
        Set<String> skills,
        int profileCompletion) {
}