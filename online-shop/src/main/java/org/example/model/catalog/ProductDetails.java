package org.example.model.catalog;

import java.util.List;

import org.example.model.common.DomainException;

/**
 * The descriptive information of a product that a manager can edit.
 *
 * @param name        the product name; never blank
 * @param description a free-text description; empty if not provided
 * @param brand       the brand name; never blank
 * @param imageUrls   the addresses of product images, in display order
 */
public record ProductDetails(String name, String description, String brand,
        List<String> imageUrls) {

    private static final int MAX_NAME_LENGTH = 120;
    private static final int MAX_DESCRIPTION_LENGTH = 2000;

    /**
     * Creates product details.
     *
     * <p>EFFECTS: Throws DomainException if name or brand is blank, or if name or description
     * is too long. Otherwise stores trimmed values and an unmodifiable copy of imageUrls
     * (empty if null).
     */
    public ProductDetails {
        if (name == null || name.isBlank()) {
            throw new DomainException("Product name cannot be empty.");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new DomainException("Product name is too long.");
        }
        if (brand == null || brand.isBlank()) {
            throw new DomainException("Brand cannot be empty.");
        }
        description = description == null ? "" : description.trim();
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new DomainException("Product description is too long.");
        }
        name = name.trim();
        brand = brand.trim();
        imageUrls = imageUrls == null ? List.of() : List.copyOf(imageUrls);
    }
}
