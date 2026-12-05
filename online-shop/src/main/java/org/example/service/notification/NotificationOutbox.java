package org.example.service.notification;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A simulated mail and SMS sender that keeps every message in memory.
 *
 * <p>In a real deployment this class would be replaced by an e-mail or SMS provider; the rest
 * of the application only depends on the {@link NotificationSender} and
 * {@link SentNotifications} interfaces.
 */
public class NotificationOutbox implements NotificationSender, SentNotifications {

    private final List<Notification> sent = new ArrayList<>();
    private final Clock clock;

    public NotificationOutbox(Clock clock) {
        this.clock = clock;
    }

    /**
     * Sends a message.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Appends the message to the outbox and returns it.
     */
    @Override
    public Notification send(String recipient, String subject, String body) {
        Notification notification =
                new Notification(recipient, subject, body, LocalDateTime.now(clock));
        sent.add(notification);
        return notification;
    }

    /** Returns the most recent message sent to recipient, if any. */
    @Override
    public Optional<Notification> latestFor(String recipient) {
        for (int i = sent.size() - 1; i >= 0; i--) {
            if (sent.get(i).recipient().equals(recipient)) {
                return Optional.of(sent.get(i));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Notification> all() {
        return List.copyOf(sent);
    }
}
