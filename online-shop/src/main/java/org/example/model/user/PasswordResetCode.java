package org.example.model.user;

import java.time.LocalDateTime;
import java.util.Objects;

import org.example.model.common.DomainException;

/**
 * A one-time recovery code sent to a customer who forgot the password.
 *
 * <p>The code can be used once and only before it expires.
 */
public class PasswordResetCode {

    private final UserId userId;
    private final String code;
    private final LocalDateTime expiresAt;
    private boolean used;

    public PasswordResetCode(UserId userId, String code, LocalDateTime expiresAt) {
        this.userId = Objects.requireNonNull(userId, "userId");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt");
        if (code == null || code.isBlank()) {
            throw new DomainException("Recovery code is required.");
        }
        this.code = code;
    }

    public UserId userId() {
        return userId;
    }

    public String code() {
        return code;
    }

    public LocalDateTime expiresAt() {
        return expiresAt;
    }

    /** Returns true if candidate equals this code, the code is unused and not expired. */
    public boolean accepts(String candidate, LocalDateTime now) {
        return !used && code.equals(candidate) && now.isBefore(expiresAt);
    }

    /**
     * Uses up the code.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if accepts(candidate, now) is false; otherwise marks
     * the code as used so it cannot be accepted again.
     */
    public void consume(String candidate, LocalDateTime now) {
        if (!accepts(candidate, now)) {
            throw new DomainException("Recovery code is invalid or has expired.");
        }
        used = true;
    }
}
