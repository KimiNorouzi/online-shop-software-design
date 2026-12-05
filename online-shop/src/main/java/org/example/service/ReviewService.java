package org.example.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;
import org.example.model.common.DomainException;
import org.example.model.review.Rating;
import org.example.model.review.Review;
import org.example.model.review.ReviewId;
import org.example.model.review.ReviewText;
import org.example.model.review.ReviewerName;
import org.example.model.user.SessionToken;
import org.example.model.user.User;
import org.example.service.dto.ReviewView;
import org.example.service.exception.NotFoundException;
import org.example.service.storage.IdGenerator;
import org.example.service.storage.InMemoryRepository;
import org.example.service.storage.OrderRepository;
import org.example.service.storage.ReviewRepository;

/**
 * Lets customers who bought a product rate it and comment on it.
 *
 * <p>Covers user stories 30 (comment), 31 (rating) and 32 (read reviews). Each customer has
 * one review per product; rating or commenting again updates it.
 */
public class ReviewService {

    private final AuthService auth;
    private final ReviewRepository reviews;
    private final InMemoryRepository<ProductId, Product> products;
    private final OrderRepository orders;
    private final IdGenerator ids;
    private final Clock clock;

    public ReviewService(AuthService auth, ReviewRepository reviews,
            InMemoryRepository<ProductId, Product> products, OrderRepository orders,
            IdGenerator ids, Clock clock) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.reviews = Objects.requireNonNull(reviews, "reviews");
        this.products = Objects.requireNonNull(products, "products");
        this.orders = Objects.requireNonNull(orders, "orders");
        this.ids = Objects.requireNonNull(ids, "ids");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Rates a purchased product.
     *
     * <p>MODIFIES: the customer's review of the product and the product's rating summary.
     * EFFECTS: Throws AuthenticationException without an active session, NotFoundException
     * if the product does not exist, and DomainException if the customer has no paid order
     * containing the product. Otherwise stores the rating (replacing an earlier one), updates
     * the product's average and returns the review. Ratings outside 1..5 cannot be expressed
     * because {@link Rating} rejects them.
     */
    public Review rateProduct(SessionToken token, ProductId productId, Rating rating) {
        User customer = auth.requireUser(token);
        Product product = requirePurchasedProduct(customer, productId);
        Optional<Review> existing = reviews.findByAuthorAndProduct(customer.id(), productId);
        if (existing.isEmpty()) {
            Review review = Review.ofRating(newId(), productId, customer.id(),
                    ReviewerName.fromFullName(customer.fullName()), rating, now());
            product.addRating(rating);
            return reviews.save(review);
        }
        Review review = existing.get();
        Optional<Rating> previous = review.rate(rating, now());
        previous.ifPresentOrElse(old -> product.replaceRating(old, rating),
                () -> product.addRating(rating));
        return review;
    }

    /**
     * Writes or replaces the customer's comment on a purchased product.
     *
     * <p>MODIFIES: the customer's review of the product.
     * EFFECTS: Throws as rateProduct does. Empty or over-long comments cannot be expressed
     * because {@link ReviewText} rejects them. Otherwise stores the comment, which becomes
     * visible to other customers, and returns the review.
     */
    public Review commentOnProduct(SessionToken token, ProductId productId, ReviewText comment) {
        User customer = auth.requireUser(token);
        requirePurchasedProduct(customer, productId);
        Optional<Review> existing = reviews.findByAuthorAndProduct(customer.id(), productId);
        if (existing.isEmpty()) {
            return reviews.save(Review.ofComment(newId(), productId, customer.id(),
                    ReviewerName.fromFullName(customer.fullName()), comment, now()));
        }
        existing.get().writeComment(comment, now());
        return existing.get();
    }

    /**
     * Returns the published reviews of a product: those with a comment, newest first, with
     * only the reviewer's public name.
     */
    public List<ReviewView> productReviews(ProductId productId) {
        return reviews.findPublishedByProduct(productId).stream()
                .map(ReviewView::from)
                .toList();
    }

    /** Returns true if the logged-in customer may review the product. */
    public boolean canReview(SessionToken token, ProductId productId) {
        User customer = auth.requireUser(token);
        return orders.hasPaidOrderContaining(customer.id(), productId);
    }

    private Product requirePurchasedProduct(User customer, ProductId productId) {
        Product product = products.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product " + productId
                        + " was not found."));
        if (!orders.hasPaidOrderContaining(customer.id(), productId)) {
            throw new DomainException("You can only review products you have bought.");
        }
        return product;
    }

    private ReviewId newId() {
        return new ReviewId(ids.next("R"));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
