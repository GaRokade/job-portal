package com.jobportal.event;

import com.jobportal.enums.NotificationType;

/** Published when an in-app notification is created. Carries plain values, never entities. */
public record NotificationCreatedEvent(
        String recipientEmail,
        String recipientName,
        NotificationType type,
        String message) {
}