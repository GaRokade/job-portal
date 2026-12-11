package com.jobportal.dto;

import java.time.LocalDateTime;

import com.jobportal.entity.AuditLog;
import com.jobportal.enums.AuditAction;

public record AuditLogResponse(
        Long id,
        Long adminId,
        AuditAction action,
        String targetType,
        Long targetId,
        String details,
        LocalDateTime createdAt) {

    public static AuditLogResponse from(AuditLog a) {
        return new AuditLogResponse(a.getId(), a.getAdminId(), a.getAction(),
                a.getTargetType(), a.getTargetId(), a.getDetails(), a.getCreatedAt());
    }
}