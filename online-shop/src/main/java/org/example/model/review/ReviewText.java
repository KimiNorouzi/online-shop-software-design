package org.example.model.review;

import org.example.model.common.DomainException;

/**
 * The text of a customer comment about a product.
 *
 * @param value the trimmed comment; between 1 and {@link #MAX_LENGTH} characters
 */
public record ReviewText(String value) {

    public static final int MAX_LENGTH = 500;

    /**
     * Creates a comment text.
     *
     * <p>EFFECTS: Throws DomainException if value is blank or longer than 500 characters.
     */
    public ReviewText {
        if (value == null || value.isBlank()) {
            throw new DomainException("Comment text cannot be empty.");
        }
        if (value.trim().length() > MAX_LENGTH) {
            throw new DomainException(
                    "Comment cannot be longer than " + MAX_LENGTH + " characters.");
        }
        value = value.trim();
    }

    @Override
    public String toString() {
        return value;
    }
}
