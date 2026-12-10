package com.jobportal.dto;

import java.util.Map;

import com.jobportal.enums.ApplicationStatus;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.RoleName;

public record AdminStatsResponse(
        long totalUsers,
        Map<RoleName, Long> usersByRole,
        long blockedUsers,
        long pendingRecruiters,
        long newUsersLast7Days,
        long totalJobs,
        Map<JobStatus, Long> jobsByStatus,
        long totalApplications,
        Map<ApplicationStatus, Long> applicationsByStatus,
        long applicationsLast7Days) {
}