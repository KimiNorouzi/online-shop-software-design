package org.example.service.storage;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.example.model.catalog.ProductId;
import org.example.model.review.Review;
import org.example.model.review.ReviewId;
import org.example.model.user.UserId;
import org.example.service.repository.ReviewRepository;

/** Stores customer reviews. */
public class InMemoryReviewRepository extends AbstractInMemoryRepository<ReviewId, Review>
        implements ReviewRepository {

    public InMemoryReviewRepository() {
        super(Review::id);
    }

    /** Returns the reviews of a product, newest first. */
    @Override
    public List<Review> findByProduct(ProductId productId) {
        return store.findAll(review -> review.productId().equals(productId)).stream()
                .sorted(Comparator.comparing(Review::updatedAt).reversed())
                .toList();
    }

    /**
     * Returns the reviews of a product that other customers may see: those with a comment,
     * newest first.
     */
    @Override
    public List<Review> findPublishedByProduct(ProductId productId) {
        return findByProduct(productId).stream().filter(Review::hasComment).toList();
    }

    @Override
    public Optional<Review> findByAuthorAndProduct(UserId authorId, ProductId productId) {
        return store.findFirst(review -> review.isWrittenBy(authorId)
                && review.productId().equals(productId));
    }
}
