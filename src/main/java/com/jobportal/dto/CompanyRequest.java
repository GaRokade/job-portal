package com.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompanyRequest(

        @NotBlank(message = "Company name is required")
        @Size(max = 150, message = "Company name must be at most 150 characters")
        String name,

        @Size(max = 3000, message = "Description must be at most 3000 characters")
        String description,

        @Pattern(regexp = "^https?://\\S+$", message = "Website must start with http:// or https://")
        @Size(max = 255, message = "Website must be at most 255 characters")
        String website,

        @Size(max = 150, message = "Location must be at most 150 characters")
        String location,

        @Size(max = 100, message = "Industry must be at most 100 characters")
        String industry,

        @Pattern(regexp = "^https?://\\S+$", message = "Logo URL must start with http:// or https://")
        @Size(max = 500, message = "Logo URL must be at most 500 characters")
        String logoUrl) {
}