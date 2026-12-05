package org.example.model.review;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.example.model.catalog.ProductId;
import org.example.model.user.UserId;

/**
 * The opinion of one customer about one product: a rating, a comment, or both.
 *
 * <p>Each customer has at most one review per product. Rating again or commenting again
 * updates the same review instead of creating a new one.
 *
 * <p>Representation invariant: at least one of {@code rating} and {@code comment} is
 * non-null, and {@code updatedAt} is not before {@code createdAt}.
 */
public class Review {

    private final ReviewId id;
    private final ProductId productId;
    private final UserId authorId;
    private final ReviewerName authorName;
    private final LocalDateTime createdAt;
    private Rating rating;
    private ReviewText comment;
    private LocalDateTime updatedAt;

    private Review(ReviewId id, ProductId productId, UserId authorId, ReviewerName authorName,
            Rating rating, ReviewText comment, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.productId = Objects.requireNonNull(productId, "productId");
        this.authorId = Objects.requireNonNull(authorId, "authorId");
        this.authorName = Objects.requireNonNull(authorName, "authorName");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = createdAt;
        this.rating = rating;
        this.comment = comment;
        checkRep();
    }

    /** Creates a review that only contains a rating. */
    public static Review ofRating(ReviewId id, ProductId productId, UserId authorId,
            ReviewerName authorName, Rating rating, LocalDateTime now) {
        return new Review(id, productId, authorId, authorName,
                Objects.requireNonNull(rating, "rating"), null, now);
    }

    /** Creates a review that only contains a comment. */
    public static Review ofComment(ReviewId id, ProductId productId, UserId authorId,
            ReviewerName authorName, ReviewText comment, LocalDateTime now) {
        return new Review(id, productId, authorId, authorName, null,
                Objects.requireNonNull(comment, "comment"), now);
    }

    public ReviewId id() {
        return id;
    }

    public ProductId productId() {
        return productId;
    }

    public UserId authorId() {
        return authorId;
    }

    public ReviewerName authorName() {
        return authorName;
    }

    public Optional<Rating> rating() {
        return Optional.ofNullable(rating);
    }

    public Optional<ReviewText> comment() {
        return Optional.ofNullable(comment);
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public LocalDateTime updatedAt() {
        return updatedAt;
    }

    public boolean hasComment() {
        return comment != null;
    }

    public boolean isWrittenBy(UserId userId) {
        return authorId.equals(userId);
    }

    /**
     * Sets or replaces the rating of this review.
     *
     * <p>REQUIRES: newRating is non-null.
     * MODIFIES: this.
     * EFFECTS: Returns the previous rating (empty if there was none) and stores newRating.
     */
    public Optional<Rating> rate(Rating newRating, LocalDateTime now) {
        Optional<Rating> previous = rating();
        this.rating = Objects.requireNonNull(newRating, "newRating");
        touch(now);
        return previous;
    }

    /**
     * Sets or replaces the comment of this review.
     *
     * <p>REQUIRES: newComment is non-null.
     * MODIFIES: this.
     */
    public void writeComment(ReviewText newComment, LocalDateTime now) {
        this.comment = Objects.requireNonNull(newComment, "newComment");
        touch(now);
    }

    private void touch(LocalDateTime now) {
        this.updatedAt = Objects.requireNonNull(now, "now");
        checkRep();
    }

    private void checkRep() {
        assert rating != null || comment != null : "empty review";
        assert !updatedAt.isBefore(createdAt) : "update before creation";
    }
}
