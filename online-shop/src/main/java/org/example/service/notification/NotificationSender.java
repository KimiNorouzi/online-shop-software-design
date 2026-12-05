package org.example.service.notification;

/**
 * Sends e-mail or SMS messages to customers.
 *
 * <p>Services that send messages depend on this interface only. The simulated
 * {@link NotificationOutbox} implements it today; a real e-mail or SMS provider can replace
 * it later without changing any service (Dependency Inversion Principle).
 */
public interface NotificationSender {

    /**
     * Sends a message.
     *
     * <p>EFFECTS: Delivers the message and returns a record of it.
     */
    Notification send(String recipient, String subject, String body);
}
