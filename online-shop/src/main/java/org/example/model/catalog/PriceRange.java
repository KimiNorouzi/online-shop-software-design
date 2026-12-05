package org.example.model.catalog;

import java.util.Optional;

import org.example.model.common.DomainException;
import org.example.model.common.Money;

/**
 * A price interval used to filter products. Either bound may be missing.
 *
 * @param minimum the lowest accepted price, or null for no lower bound
 * @param maximum the highest accepted price, or null for no upper bound
 */
public record PriceRange(Money minimum, Money maximum) {

    /**
     * Creates a price range.
     *
     * <p>EFFECTS: Throws DomainException if both bounds are present and minimum is greater
     * than maximum. Negative bounds cannot exist because {@link Money} is never negative.
     */
    public PriceRange {
        if (minimum != null && maximum != null && minimum.isGreaterThan(maximum)) {
            throw new DomainException("Minimum price cannot be greater than maximum price.");
        }
    }

    public Optional<Money> min() {
        return Optional.ofNullable(minimum);
    }

    public Optional<Money> max() {
        return Optional.ofNullable(maximum);
    }

    /** Returns true if {@code price} lies inside the range, bounds included. */
    public boolean contains(Money price) {
        boolean aboveMinimum = minimum == null || !price.isLessThan(minimum);
        boolean belowMaximum = maximum == null || !price.isGreaterThan(maximum);
        return aboveMinimum && belowMaximum;
    }
}
