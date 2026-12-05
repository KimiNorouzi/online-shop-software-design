package org.example.model.order;

import org.example.model.common.DomainException;

/**
 * The identity of an order.
 *
 * @param value the textual identifier, for example {@code O-1001}
 */
public record OrderId(String value) {

    public OrderId {
        if (value == null || value.isBlank()) {
            throw new DomainException("Order id is required.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
