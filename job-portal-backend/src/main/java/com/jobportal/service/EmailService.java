package com.jobportal.service;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.jobportal.enums.NotificationType;
import com.jobportal.util.EmailTemplates;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;
    private final String appName;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.enabled:true}") boolean enabled,
                        @Value("${app.mail.from}") String from,
                        @Value("${app.mail.app-name:Job Portal}") String appName) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
        this.appName = appName;
    }

    /** Never throws: a mail problem must not break the business action that triggered it. */
    public void sendNotificationEmail(String to, String recipientName, NotificationType type, String message) {
        if (!enabled) {
            log.debug("Email disabled, skipping message to {}", mask(to));
            return;
        }
        if (to == null || to.isBlank()) {
            return;
        }
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, false, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(EmailTemplates.subject(appName, type));
            helper.setText(EmailTemplates.html(appName, recipientName, message), true);
            mailSender.send(mime);
            log.info("Email sent to {} ({})", mask(to), type);
        } catch (Exception ex) {
            // Includes MailException (server down, timeout, auth failure) and MessagingException
            log.warn("Could not send {} email to {}: {}", type, mask(to), ex.getMessage());
        }
    }

    /** a***@domain.com: enough to debug, not enough to leak the address into logs. */
    private static String mask(String email) {
        if (email == null) {
            return "null";
        }
        int at = email.indexOf('@');
        return at <= 1 ? "***" : email.charAt(0) + "***" + email.substring(at);
    }
}