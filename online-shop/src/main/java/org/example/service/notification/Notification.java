package org.example.service.notification;

import java.time.LocalDateTime;

/**
 * A message that the store sent to a customer (by e-mail or SMS).
 *
 * @param recipient the e-mail address or mobile number
 * @param subject   the subject line
 * @param body      the text of the message
 * @param sentAt    when the message was sent
 */
public record Notification(String recipient, String subject, String body,
        LocalDateTime sentAt) {
}
