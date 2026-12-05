package org.example.model.user;

import java.time.LocalDateTime;
import java.util.Objects;

import org.example.model.common.DomainException;

/**
 * A login session of a user, opened at login and ended at logout.
 *
 * <p>Once a session has ended it can never become active again, so a token that was used
 * before logout cannot reach the customer's private area any more.
 */
public class Session {

    private final SessionToken token;
    private final UserId userId;
    private final LocalDateTime startedAt;
    private LocalDateTime endedAt;

    public Session(SessionToken token, UserId userId, LocalDateTime startedAt) {
        this.token = Objects.requireNonNull(token, "token");
        this.userId = Objects.requireNonNull(userId, "userId");
        this.startedAt = Objects.requireNonNull(startedAt, "startedAt");
    }

    public SessionToken token() {
        return token;
    }

    public UserId userId() {
        return userId;
    }

    public LocalDateTime startedAt() {
        return startedAt;
    }

    public boolean isActive() {
        return endedAt == null;
    }

    /**
     * Ends the session.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the session has already ended; otherwise records
     * endTime and makes isActive() false from now on.
     */
    public void end(LocalDateTime endTime) {
        if (!isActive()) {
            throw new DomainException("Session has already ended.");
        }
        this.endedAt = Objects.requireNonNull(endTime, "endTime");
    }
}
