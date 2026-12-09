package com.jobportal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import com.jobportal.entity.Job;
import com.jobportal.entity.Skill;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.JobType;

public record JobResponse(
        Long id,
        String title,
        String description,
        String location,
        JobType jobType,
        Integer minExperience,
        Integer maxExperience,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        JobStatus status,
        LocalDate applicationDeadline,
        String companyName,
        Long postedById,
        Set<String> skills,
        LocalDateTime createdAt) {

    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getJobType(),
                job.getMinExperience(),
                job.getMaxExperience(),
                job.getMinSalary(),
                job.getMaxSalary(),
                job.getStatus(),
                job.getApplicationDeadline(),
                job.getCompany().getName(),
                job.getPostedBy().getId(),
                job.getRequiredSkills().stream().map(Skill::getName).collect(Collectors.toSet()),
                job.getCreatedAt());
    }
}