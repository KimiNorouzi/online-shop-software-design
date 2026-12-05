package org.example.model.catalog;

import org.example.model.common.DomainException;

/**
 * The identity of a product category.
 *
 * @param value the textual identifier, for example {@code C-1001}
 */
public record CategoryId(String value) {

    public CategoryId {
        if (value == null || value.isBlank()) {
            throw new DomainException("Category id is required.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
