package org.example.model.review;

import org.example.model.common.DomainException;

/**
 * A score from 1 to 5 that a customer gives to a product.
 *
 * @param stars the score; always between {@link #MIN} and {@link #MAX}
 */
public record Rating(int stars) {

    public static final int MIN = 1;
    public static final int MAX = 5;

    /**
     * Creates a rating.
     *
     * <p>EFFECTS: Throws DomainException if stars is outside the range 1 to 5.
     */
    public Rating {
        if (stars < MIN || stars > MAX) {
            throw new DomainException("Rating must be between " + MIN + " and " + MAX + ".");
        }
    }

    @Override
    public String toString() {
        return stars + "/" + MAX;
    }
}
