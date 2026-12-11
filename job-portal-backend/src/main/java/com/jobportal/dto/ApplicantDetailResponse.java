package com.jobportal.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import com.jobportal.enums.ApplicationStatus;

public record ApplicantDetailResponse(
        Long applicationId,
        ApplicationStatus status,
        String coverLetter,
        LocalDateTime appliedAt,
        Long jobId,
        String jobTitle,
        CandidateInfo candidate,
        ResumeInfo resume,
        List<String> matchedSkills,
        List<String> missingSkills) {

    public record CandidateInfo(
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
            Set<String> skills) {
    }

    public record ResumeInfo(
            Long id,
            String fileName,
            String fileType,
            Long fileSize,
            String downloadUrl) {
    }
    
}