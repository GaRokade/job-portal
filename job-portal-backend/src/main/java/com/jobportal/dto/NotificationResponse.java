package com.jobportal.dto;

import java.time.LocalDateTime;

import com.jobportal.entity.Notification;
import com.jobportal.enums.NotificationType;

public record NotificationResponse(
        Long id,
        String message,
        NotificationType type,
        boolean read,
        LocalDateTime createdAt) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getMessage(), n.getType(), n.isRead(), n.getCreatedAt());
    }
}