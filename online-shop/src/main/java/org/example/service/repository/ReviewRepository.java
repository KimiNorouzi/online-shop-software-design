package org.example.service.repository;

import java.util.List;
import java.util.Optional;

import org.example.model.catalog.ProductId;
import org.example.model.review.Review;
import org.example.model.review.ReviewId;
import org.example.model.user.UserId;

/** Stores customer reviews. */
public interface ReviewRepository extends Repository<ReviewId, Review> {

    /** Returns the reviews of a product, newest first. */
    List<Review> findByProduct(ProductId productId);

    /** Returns the reviews of a product that have a comment, newest first. */
    List<Review> findPublishedByProduct(ProductId productId);

    Optional<Review> findByAuthorAndProduct(UserId authorId, ProductId productId);
}
