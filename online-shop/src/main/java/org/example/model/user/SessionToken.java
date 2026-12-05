package org.example.model.user;

import org.example.model.common.DomainException;

/**
 * The secret value that identifies one login session.
 *
 * @param value the random token text
 */
public record SessionToken(String value) {

    public SessionToken {
        if (value == null || value.isBlank()) {
            throw new DomainException("Session token is required.");
        }
    }
}
