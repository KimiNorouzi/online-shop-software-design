package org.example.service.notification;

import java.util.List;
import java.util.Optional;

/**
 * Read access to the messages that were sent, used by the terminal interface to show the
 * simulated e-mail or SMS. Kept separate from {@link NotificationSender} so that senders do
 * not depend on reading and readers cannot send (Interface Segregation Principle).
 */
public interface SentNotifications {

    /** Returns the most recent message sent to recipient, if any. */
    Optional<Notification> latestFor(String recipient);

    /** Returns every sent message, oldest first. */
    List<Notification> all();
}
