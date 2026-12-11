//package com.jobportal.service;
//
//import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.doThrow;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.verifyNoInteractions;
//import static org.mockito.Mockito.when;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.ArgumentCaptor;
//import org.springframework.mail.MailSendException;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.JavaMailSenderImpl;
//
//import com.jobportal.enums.NotificationType;
//
//import jakarta.mail.internet.MimeMessage;
//
//class EmailServiceTests {
//
//    private JavaMailSender sender;
//
//    @BeforeEach
//    void setUp() {
//        sender = mock(JavaMailSender.class);
//        // a real, empty MimeMessage so the helper has something to fill in
//        when(sender.createMimeMessage()).thenReturn(new JavaMailSenderImpl().createMimeMessage());
//    }
//
//    private EmailService service(boolean enabled) {
//        return new EmailService(sender, enabled, "no-reply@jobportal.local", "Job Portal");
//    }
//
//    @Test
//    void shouldSendHtmlEmailWithSubjectAndRecipient() throws Exception {
//        service(true).sendNotificationEmail(
//                "asha@test.com", "Asha", NotificationType.STATUS_CHANGED, "Your application is now SHORTLISTED");
//
//        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
//        verify(sender).send(captor.capture());
//        MimeMessage sent = captor.getValue();
//
//        assertEquals("[Job Portal] Application update", sent.getSubject());
//        assertEquals("asha@test.com", sent.getAllRecipients()[0].toString());
//        assertEquals("no-reply@jobportal.local", sent.getFrom()[0].toString());
//        assertTrue(((String) sent.getContent()).contains("SHORTLISTED"));
//    }
//
//    @Test
//    void shouldDoNothingWhenDisabled() {
//        service(false).sendNotificationEmail("asha@test.com", "Asha", NotificationType.SYSTEM, "Hi");
//
//        verifyNoInteractions(sender);
//    }
//
//    @Test
//    void shouldSwallowMailServerFailures() {
//        doThrow(new MailSendException("SMTP server is down")).when(sender).send(any(MimeMessage.class));
//
//        assertDoesNotThrow(() -> service(true)
//                .sendNotificationEmail("asha@test.com", "Asha", NotificationType.SYSTEM, "Hi"));
//    }
//
//    @Test
//    void shouldSkipBlankRecipient() {
//        service(true).sendNotificationEmail("  ", "Asha", NotificationType.SYSTEM, "Hi");
//
//        verifyNoInteractions(sender);
//    }
//}