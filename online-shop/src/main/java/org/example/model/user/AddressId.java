package org.example.model.user;

import org.example.model.common.DomainException;

/**
 * The identity of an address inside a user's address book.
 *
 * @param value the textual identifier, for example {@code A-1001}
 */
public record AddressId(String value) {

    public AddressId {
        if (value == null || value.isBlank()) {
            throw new DomainException("Address id is required.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
