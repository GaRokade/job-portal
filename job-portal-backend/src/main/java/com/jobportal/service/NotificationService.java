package com.jobportal.service;

import java.util.List;
import java.util.Set;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dto.NotificationResponse;
import com.jobportal.dto.PageResponse;
import com.jobportal.entity.Notification;
import com.jobportal.entity.User;
import com.jobportal.enums.NotificationType;
import com.jobportal.event.NotificationCreatedEvent;
import com.jobportal.exception.ForbiddenActionException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.NotificationRepository;
import com.jobportal.util.PageRequests;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
   
    private final ApplicationEventPublisher eventPublisher;
    @Transactional
    public Notification createNotification(User user, String message, NotificationType type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setType(type);
        Notification saved = notificationRepository.save(notification);

        // Plain values only: the listener runs after commit, on another thread, with no Hibernate session
        eventPublisher.publishEvent(
                new NotificationCreatedEvent(user.getEmail(), user.getFullName(), type, message));
        return saved;
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getUserNotifications(Long userId, boolean unreadOnly, int page, int size) {
        Pageable pageable = PageRequests.of(page, size, "createdAt", "desc", Set.of("createdAt"));
        Page<Notification> result = unreadOnly
                ? notificationRepository.findByUserIdAndReadFalse(userId, pageable)
                : notificationRepository.findByUserId(userId, pageable);
        return PageResponse.from(result, NotificationResponse::from);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id " + notificationId));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ForbiddenActionException("You cannot modify another user's notification");
        }
        notification.setRead(true);   // dirty checking: no save() needed
    }
}