package org.example.model.user;

import org.example.model.common.DomainException;

/** The rules a new password has to follow before it is hashed and stored. */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 64;

    private PasswordPolicy() {
    }

    /**
     * Checks a raw password against the policy.
     *
     * <p>EFFECTS: Throws DomainException if rawPassword is null, shorter than
     * {@link #MIN_LENGTH}, longer than {@link #MAX_LENGTH}, or does not contain at least one
     * letter and one digit; otherwise returns normally.
     */
    public static void validate(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new DomainException("Password is required.");
        }
        if (rawPassword.length() < MIN_LENGTH || rawPassword.length() > MAX_LENGTH) {
            throw new DomainException(
                    "Password must be between " + MIN_LENGTH + " and " + MAX_LENGTH
                    + " characters.");
        }
        boolean hasLetter = rawPassword.chars().anyMatch(Character::isLetter);
        boolean hasDigit = rawPassword.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new DomainException("Password must contain both letters and digits.");
        }
    }
}
