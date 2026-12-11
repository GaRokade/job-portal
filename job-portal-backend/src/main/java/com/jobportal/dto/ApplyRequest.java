package com.jobportal.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplyRequest(

        @NotNull(message = "Resume id is required")
        Long resumeId,

        @Size(max = 2000, message = "Cover letter must be at most 2000 characters")
        String coverLetter) {
}