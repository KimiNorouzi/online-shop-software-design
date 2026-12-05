package org.example.model.catalog;

import org.example.model.common.DomainException;
import org.example.model.common.Quantity;

/**
 * The number of units of a product available in the warehouse.
 *
 * <p>A stock level can be zero but never negative; operations that would make it negative
 * are rejected instead of being applied.
 *
 * @param units the available units
 */
public record Stock(int units) {

    public static final Stock EMPTY = new Stock(0);

    public Stock {
        if (units < 0) {
            throw new DomainException("Stock cannot be negative.");
        }
    }

    public boolean isEmpty() {
        return units == 0;
    }

    /** Returns true if this stock has at least {@code quantity} units. */
    public boolean covers(Quantity quantity) {
        return units >= quantity.value();
    }

    /** Returns a new stock level increased by {@code quantity}. */
    public Stock increase(Quantity quantity) {
        return new Stock(Math.addExact(units, quantity.value()));
    }

    /**
     * Returns a new stock level decreased by {@code quantity}.
     *
     * <p>EFFECTS: Throws DomainException if this stock does not cover quantity.
     */
    public Stock decrease(Quantity quantity) {
        if (!covers(quantity)) {
            throw new DomainException(
                    "Only " + units + " unit(s) in stock; cannot remove " + quantity + ".");
        }
        return new Stock(units - quantity.value());
    }

    @Override
    public String toString() {
        return Integer.toString(units);
    }
}
