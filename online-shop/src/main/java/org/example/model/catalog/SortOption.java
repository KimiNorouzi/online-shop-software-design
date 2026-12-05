package org.example.model.catalog;

import java.util.Comparator;

/**
 * The only orders in which a customer may sort products.
 *
 * <p>Because this is an enum, an option outside the allowed list cannot be selected.
 */
public enum SortOption {
    CHEAPEST(Comparator.comparing(Product::price)),
    MOST_EXPENSIVE(Comparator.comparing(Product::price).reversed()),
    NEWEST(Comparator.comparing(Product::createdAt).reversed()),
    MOST_POPULAR(Comparator.comparingInt(Product::unitsSold).reversed()),
    HIGHEST_RATED(Comparator.comparingDouble(Product::averageRating).reversed());

    private final Comparator<Product> order;

    SortOption(Comparator<Product> order) {
        this.order = order;
    }

    /** Returns the comparator, with the product id as a tie-breaker for a stable order. */
    public Comparator<Product> comparator() {
        return order.thenComparing(product -> product.id().value());
    }
}
