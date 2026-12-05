package org.example.service.dto;

import java.time.LocalDateTime;
import java.util.Optional;

import org.example.model.review.Rating;
import org.example.model.review.Review;
import org.example.model.review.ReviewText;
import org.example.model.review.ReviewerName;

/**
 * A review as it is shown to other customers.
 *
 * <p>It contains only the shortened public name of the author, never the author's id,
 * e-mail or phone number.
 *
 * @param authorName the public name of the author
 * @param rating     the author's rating, if given
 * @param comment    the comment text
 * @param writtenAt  when the review was last updated
 */
public record ReviewView(ReviewerName authorName, Optional<Rating> rating, ReviewText comment,
        LocalDateTime writtenAt) {

    /**
     * Builds the public view of a review.
     *
     * <p>REQUIRES: review.hasComment().
     */
    public static ReviewView from(Review review) {
        return new ReviewView(review.authorName(), review.rating(),
                review.comment().orElseThrow(), review.updatedAt());
    }
}
