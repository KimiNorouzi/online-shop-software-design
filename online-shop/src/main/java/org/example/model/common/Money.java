package org.example.model.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * An immutable, non-negative amount of money in the store currency (Toman).
 *
 * <p>The store works with whole Toman amounts, so every value is kept with scale zero.
 * Because the value can never be negative, a negative price or total cannot exist anywhere
 * in the model.
 *
 * @param amount the amount in Toman; never null and never negative
 */
public record Money(BigDecimal amount) implements Comparable<Money> {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    /**
     * Creates a money value.
     *
     * <p>REQUIRES: nothing.
     * EFFECTS: Throws DomainException if amount is null, negative or has a fractional part;
     * otherwise stores the amount with scale zero.
     */
    public Money {
        if (amount == null) {
            throw new DomainException("Amount is required.");
        }
        if (amount.signum() < 0) {
            throw new DomainException("Amount cannot be negative.");
        }
        if (amount.stripTrailingZeros().scale() > 0) {
            throw new DomainException("Amount must be a whole number of Toman.");
        }
        amount = amount.setScale(0, RoundingMode.UNNECESSARY);
    }

    public static Money of(long toman) {
        return new Money(BigDecimal.valueOf(toman));
    }

    /** Returns the sum of this amount and {@code other}. */
    public Money plus(Money other) {
        Objects.requireNonNull(other, "other");
        return new Money(amount.add(other.amount));
    }

    /**
     * Returns this amount minus {@code other}.
     *
     * <p>EFFECTS: Throws DomainException if the result would be negative.
     */
    public Money minus(Money other) {
        Objects.requireNonNull(other, "other");
        return new Money(amount.subtract(other.amount));
    }

    /** Returns this amount multiplied by a positive quantity. */
    public Money times(Quantity quantity) {
        Objects.requireNonNull(quantity, "quantity");
        return new Money(amount.multiply(BigDecimal.valueOf(quantity.value())));
    }

    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    public boolean isLessThan(Money other) {
        return compareTo(other) < 0;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public String toString() {
        return String.format("%,d Toman", amount.longValueExact());
    }
}
