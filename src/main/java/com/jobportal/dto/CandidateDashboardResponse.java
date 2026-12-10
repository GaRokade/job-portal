package com.jobportal.dto;

import java.util.Map;

import com.jobportal.enums.ApplicationStatus;

public record CandidateDashboardResponse(
        long totalApplications,
        Map<ApplicationStatus, Long> applicationsByStatus,
        long savedJobs,
        long unreadNotifications) {
}