package org.example.model.user;

import org.example.model.common.DomainException;

/**
 * The identity of a user account.
 *
 * @param value the textual identifier, for example {@code U-1001}
 */
public record UserId(String value) {

    public UserId {
        if (value == null || value.isBlank()) {
            throw new DomainException("User id is required.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
