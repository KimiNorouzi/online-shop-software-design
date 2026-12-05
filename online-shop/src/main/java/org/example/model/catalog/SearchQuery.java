package org.example.model.catalog;

import java.util.Locale;

import org.example.model.common.DomainException;

/**
 * A text that a customer types to search the catalogue, such as "laptop".
 *
 * @param text the trimmed search text; between 1 and {@link #MAX_LENGTH} characters
 */
public record SearchQuery(String text) {

    public static final int MAX_LENGTH = 100;

    /**
     * Creates a search query.
     *
     * <p>EFFECTS: Throws DomainException if text is blank or longer than 100 characters.
     */
    public SearchQuery {
        if (text == null || text.isBlank()) {
            throw new DomainException("Search text cannot be empty.");
        }
        if (text.trim().length() > MAX_LENGTH) {
            throw new DomainException(
                    "Search text cannot be longer than " + MAX_LENGTH + " characters.");
        }
        text = text.trim();
    }

    /** Returns true if the product's name, brand or description contains the text. */
    public boolean matches(Product product) {
        String needle = text.toLowerCase(Locale.ROOT);
        ProductDetails details = product.details();
        return contains(details.name(), needle)
                || contains(details.brand(), needle)
                || contains(details.description(), needle);
    }

    private static boolean contains(String haystack, String needle) {
        return haystack.toLowerCase(Locale.ROOT).contains(needle);
    }
}
