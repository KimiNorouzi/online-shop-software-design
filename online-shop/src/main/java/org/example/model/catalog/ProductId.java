package org.example.model.catalog;

import org.example.model.common.DomainException;

/**
 * The identity of a product.
 *
 * @param value the textual identifier, for example {@code P-1001}
 */
public record ProductId(String value) {

    public ProductId {
        if (value == null || value.isBlank()) {
            throw new DomainException("Product id is required.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
