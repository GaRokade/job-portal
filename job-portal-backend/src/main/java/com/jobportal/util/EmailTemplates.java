package com.jobportal.util;

import org.springframework.web.util.HtmlUtils;

import com.jobportal.enums.NotificationType;

public final class EmailTemplates {

    private EmailTemplates() {
    }

    /** Fixed text per type. Never includes user input, so it can't carry injected header lines. */
    public static String subject(String appName, NotificationType type) {
        String title = switch (type) {
            case APPLICATION_RECEIVED -> "New application received";
            case STATUS_CHANGED -> "Application update";
            case JOB_POSTED -> "New job posted";
            case SYSTEM -> "Account notice";
        };
        return ("[" + appName + "] " + title).replaceAll("[\\r\\n]", " ");
    }

    public static String html(String appName, String recipientName, String message) {
        // Everything user-controlled is escaped, so "<script>" is shown as text and never runs
        String safeApp = HtmlUtils.htmlEscape(appName);
        String safeName = HtmlUtils.htmlEscape(recipientName == null ? "there" : recipientName);
        String safeMessage = HtmlUtils.htmlEscape(message);

        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:0;background:#f4f6f8;font-family:Arial,Helvetica,sans-serif;">
                  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0">
                    <tr><td align="center" style="padding:24px;">
                      <table role="presentation" width="560" cellpadding="0" cellspacing="0"
                             style="background:#ffffff;border-radius:8px;">
                        <tr><td style="background:#1f4e79;color:#ffffff;padding:16px 24px;font-size:18px;">
                          %s
                        </td></tr>
                        <tr><td style="padding:24px;color:#222222;font-size:15px;line-height:1.5;">
                          <p>Hello %s,</p>
                          <p>%s</p>
                          <p style="color:#777777;font-size:12px;">
                            This is an automated message. Please do not reply to this email.
                          </p>
                        </td></tr>
                      </table>
                    </td></tr>
                  </table>
                </body>
                </html>
                """.formatted(safeApp, safeName, safeMessage);
    }
}