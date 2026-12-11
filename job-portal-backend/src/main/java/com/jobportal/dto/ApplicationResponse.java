package com.jobportal.dto;

import java.time.LocalDateTime;

import com.jobportal.entity.Application;
import com.jobportal.enums.ApplicationStatus;

public record ApplicationResponse(
        Long id,
        Long jobId,
        String jobTitle,
        Long candidateId,
        String candidateName,
        ApplicationStatus status,
        String coverLetter,
        LocalDateTime appliedAt) {

    public static ApplicationResponse from(Application a) {
        return new ApplicationResponse(
                a.getId(),
                a.getJob().getId(),
                a.getJob().getTitle(),
                a.getCandidate().getId(),
                a.getCandidate().getFullName(),
                a.getStatus(),
                a.getCoverLetter(),
                a.getCreatedAt());
    }
}