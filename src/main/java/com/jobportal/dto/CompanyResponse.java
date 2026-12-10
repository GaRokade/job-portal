package com.jobportal.dto;

import java.time.LocalDateTime;

import com.jobportal.entity.Company;

public record CompanyResponse(
        Long id,
        String name,
        String description,
        String website,
        String location,
        String industry,
        String logoUrl,
        LocalDateTime createdAt) {

    public static CompanyResponse from(Company c) {
        return new CompanyResponse(c.getId(), c.getName(), c.getDescription(), c.getWebsite(),
                c.getLocation(), c.getIndustry(), c.getLogoUrl(), c.getCreatedAt());
    }
}