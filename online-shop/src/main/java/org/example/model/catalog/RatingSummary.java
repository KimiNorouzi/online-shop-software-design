package org.example.model.catalog;

import org.example.model.common.DomainException;
import org.example.model.review.Rating;

/**
 * The aggregated ratings of one product: how many ratings it has and their sum.
 *
 * <p>Keeping the sum instead of the average avoids rounding drift when ratings are added or
 * replaced.
 *
 * @param count the number of ratings
 * @param total the sum of all rating stars
 */
public record RatingSummary(int count, int total) {

    public static final RatingSummary NONE = new RatingSummary(0, 0);

    /**
     * Creates a summary.
     *
     * <p>EFFECTS: Throws DomainException unless total lies between count * 1 and count * 5.
     */
    public RatingSummary {
        if (count < 0 || total < count * Rating.MIN || total > count * Rating.MAX) {
            throw new DomainException("Inconsistent rating summary.");
        }
    }

    /** Returns a new summary that also includes {@code rating}. */
    public RatingSummary add(Rating rating) {
        return new RatingSummary(count + 1, total + rating.stars());
    }

    /** Returns a new summary in which {@code previous} has been replaced by {@code next}. */
    public RatingSummary replace(Rating previous, Rating next) {
        return new RatingSummary(count, total - previous.stars() + next.stars());
    }

    /** Returns the average score, or 0 if the product has no rating yet. */
    public double average() {
        return count == 0 ? 0.0 : (double) total / count;
    }
}
