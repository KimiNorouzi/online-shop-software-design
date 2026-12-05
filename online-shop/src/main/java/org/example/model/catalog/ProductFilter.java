package org.example.model.catalog;

import java.util.Locale;
import java.util.Optional;

import org.example.model.review.Rating;

/**
 * The set of conditions a customer chooses to narrow the product list.
 *
 * <p>Every condition is optional; a missing condition accepts every product. The type is
 * immutable: each {@code with...} method returns a new filter (a producer operation).
 *
 * @param categoryId  only products of this category, or null
 * @param priceRange  only products whose price lies in this range, or null
 * @param brand       only products of this brand (case-insensitive), or null
 * @param minRating   only products whose average rating is at least this value, or null
 * @param inStockOnly only products with stock greater than zero
 */
public record ProductFilter(
        CategoryId categoryId,
        PriceRange priceRange,
        String brand,
        Rating minRating,
        boolean inStockOnly) {

    /** Returns a filter that accepts every product. */
    public static ProductFilter none() {
        return new ProductFilter(null, null, null, null, false);
    }

    public ProductFilter withCategory(CategoryId newCategoryId) {
        return new ProductFilter(newCategoryId, priceRange, brand, minRating, inStockOnly);
    }

    public ProductFilter withPriceRange(PriceRange newPriceRange) {
        return new ProductFilter(categoryId, newPriceRange, brand, minRating, inStockOnly);
    }

    public ProductFilter withBrand(String newBrand) {
        String cleanBrand = newBrand == null || newBrand.isBlank() ? null : newBrand.trim();
        return new ProductFilter(categoryId, priceRange, cleanBrand, minRating, inStockOnly);
    }

    public ProductFilter withMinRating(Rating newMinRating) {
        return new ProductFilter(categoryId, priceRange, brand, newMinRating, inStockOnly);
    }

    public ProductFilter onlyInStock(boolean newInStockOnly) {
        return new ProductFilter(categoryId, priceRange, brand, minRating, newInStockOnly);
    }

    public Optional<CategoryId> category() {
        return Optional.ofNullable(categoryId);
    }

    /** Returns true if the product satisfies every condition of this filter. */
    public boolean matches(Product product) {
        return matchesCategory(product)
                && (priceRange == null || priceRange.contains(product.price()))
                && matchesBrand(product)
                && (minRating == null || product.averageRating() >= minRating.stars())
                && (!inStockOnly || product.isInStock());
    }

    private boolean matchesCategory(Product product) {
        return categoryId == null || categoryId.equals(product.categoryId());
    }

    private boolean matchesBrand(Product product) {
        return brand == null
                || brand.toLowerCase(Locale.ROOT)
                        .equals(product.details().brand().toLowerCase(Locale.ROOT));
    }
}
