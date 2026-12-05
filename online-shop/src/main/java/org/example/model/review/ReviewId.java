package org.example.model.review;

import org.example.model.common.DomainException;

/**
 * The identity of a customer review.
 *
 * @param value the textual identifier, for example {@code R-1001}
 */
public record ReviewId(String value) {

    public ReviewId {
        if (value == null || value.isBlank()) {
            throw new DomainException("Review id is required.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
