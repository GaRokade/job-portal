//package com.jobportal.util;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//import org.junit.jupiter.api.Test;
//
//import com.jobportal.enums.NotificationType;
//
//class EmailTemplatesTests {
//
//    @Test
//    void shouldBuildFixedSubjectPerType() {
//        assertEquals("[Job Portal] New application received",
//                EmailTemplates.subject("Job Portal", NotificationType.APPLICATION_RECEIVED));
//        assertEquals("[Job Portal] Application update",
//                EmailTemplates.subject("Job Portal", NotificationType.STATUS_CHANGED));
//    }
//
//    @Test
//    void shouldStripLineBreaksFromSubject() {
//        String subject = EmailTemplates.subject("Evil\r\nBcc: x@y.com", NotificationType.SYSTEM);
//
//        assertFalse(subject.contains("\r"));
//        assertFalse(subject.contains("\n"));
//    }
//
//    @Test
//    void shouldEscapeHtmlInNameAndMessage() {
//        String html = EmailTemplates.html("Job Portal", "<b>Asha</b>", "<script>alert(1)</script>");
//
//        assertFalse(html.contains("<script>"));
//        assertFalse(html.contains("<b>Asha</b>"));
//        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
//    }
//
//    @Test
//    void shouldFallBackToGenericGreetingWhenNameIsMissing() {
//        assertTrue(EmailTemplates.html("Job Portal", null, "Hi").contains("Hello there,"));
//    }
//}