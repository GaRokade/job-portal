package com.jobportal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import com.jobportal.enums.JobType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record JobRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 5000, message = "Description must be at most 5000 characters")
        String description,

        @NotBlank(message = "Location is required")
        @Size(max = 150, message = "Location must be at most 150 characters")
        String location,

        @NotNull(message = "Job type is required")
        JobType jobType,

        @PositiveOrZero(message = "Minimum experience cannot be negative")
        Integer minExperience,

        @PositiveOrZero(message = "Maximum experience cannot be negative")
        Integer maxExperience,

        @PositiveOrZero(message = "Minimum salary cannot be negative")
        BigDecimal minSalary,

        @PositiveOrZero(message = "Maximum salary cannot be negative")
        BigDecimal maxSalary,

        @FutureOrPresent(message = "Application deadline cannot be in the past")
        LocalDate applicationDeadline,

        @Size(max = 20, message = "A job can have at most 20 skills")
        Set<@NotBlank(message = "Skill names cannot be blank") String> skills) {
}