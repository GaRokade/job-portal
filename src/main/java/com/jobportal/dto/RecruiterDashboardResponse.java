package com.jobportal.dto;

import java.util.List;
import java.util.Map;

import com.jobportal.enums.ApplicationStatus;

public record RecruiterDashboardResponse(
        long totalJobs,
        long openJobs,
        long closedJobs,
        long totalApplications,
        Map<ApplicationStatus, Long> applicationsByStatus,
        List<JobApplicationStats> topJobs) {
}