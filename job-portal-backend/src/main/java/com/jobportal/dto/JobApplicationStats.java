package com.jobportal.dto;

import com.jobportal.enums.JobStatus;

public record JobApplicationStats(
        Long jobId,
        String title,
        JobStatus status,
        Long applicationCount) {
}