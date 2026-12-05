package org.example.model.common;

/**
 * A strictly positive number of items.
 *
 * <p>Using this type instead of a raw {@code int} turns the rule "quantity must be at least
 * one" into a property of the type itself, so no operation has to check it again.
 *
 * @param value the number of items; always greater than zero
 */
public record Quantity(int value) {

    public static final Quantity ONE = new Quantity(1);

    /**
     * Creates a quantity.
     *
     * <p>EFFECTS: Throws DomainException if value is less than one.
     */
    public Quantity {
        if (value < 1) {
            throw new DomainException("Quantity must be at least 1.");
        }
    }

    /** Returns a new quantity equal to this quantity plus {@code other}. */
    public Quantity plus(Quantity other) {
        return new Quantity(Math.addExact(value, other.value));
    }

    @Override
    public String toString() {
        return Integer.toString(value);
    }
}
