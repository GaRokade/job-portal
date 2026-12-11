package com.jobportal.dto;

import java.math.BigDecimal;
import java.util.List;

import com.jobportal.enums.JobType;

public record JobSearchCriteria(
        String keyword,
        String location,
        JobType jobType,
        Integer experience,
        BigDecimal minSalary,
        List<String> skills) {
}