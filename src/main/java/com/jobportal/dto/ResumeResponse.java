package com.jobportal.dto;

import java.time.LocalDateTime;

import com.jobportal.entity.Resume;

public record ResumeResponse(
        Long id,
        String fileName,
        String fileType,
        Long fileSize,
        String downloadUrl,
        LocalDateTime uploadedAt) {

    public static ResumeResponse from(Resume r) {
        return new ResumeResponse(r.getId(), r.getOriginalFileName(), r.getFileType(), r.getFileSize(),
                "/api/resumes/" + r.getId() + "/download", r.getCreatedAt());
    }
}