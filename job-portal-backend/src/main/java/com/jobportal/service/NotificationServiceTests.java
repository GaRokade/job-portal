//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.context.ApplicationEventPublisher;
//
//import com.jobportal.entity.Notification;
//import com.jobportal.entity.User;
//import com.jobportal.enums.NotificationType;
//import com.jobportal.event.NotificationCreatedEvent;
//import com.jobportal.repository.NotificationRepository;
//
//@ExtendWith(MockitoExtension.class)
//class NotificationServiceTests {
//
//    @Mock private NotificationRepository notificationRepository;
//    @Mock private ApplicationEventPublisher eventPublisher;
//
//    @InjectMocks
//    private NotificationService notificationService;
//
//    @Test
//    void shouldPublishEventWithRecipientDetails() {
//        User user = new User();
//        user.setFullName("Rohit");
//        user.setEmail("rohit@infosolutions.com");
//        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));
//
//        notificationService.createNotification(user, "Asha applied for Java Developer",
//                NotificationType.APPLICATION_RECEIVED);
//
//        ArgumentCaptor<NotificationCreatedEvent> captor = ArgumentCaptor.forClass(NotificationCreatedEvent.class);
//        verify(eventPublisher).publishEvent(captor.capture());
//        NotificationCreatedEvent event = captor.getValue();
//        assertEquals("rohit@infosolutions.com", event.recipientEmail());
//        assertEquals("Rohit", event.recipientName());
//        assertEquals(NotificationType.APPLICATION_RECEIVED, event.type());
//    }
//}