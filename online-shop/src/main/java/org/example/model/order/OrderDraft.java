package org.example.model.order;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.user.AddressDetails;
import org.example.model.user.UserId;

/**
 * A checkout in progress: the cart content turned into priced lines, waiting for a shipping
 * address before it becomes an {@link Order}.
 *
 * <p>The total is always derived from the lines, so the customer can see the final amount but
 * has no way to change it.
 */
public class OrderDraft {

    private final UserId customerId;
    private final List<OrderLine> lines;
    private AddressDetails shippingAddress;

    /**
     * Creates a draft.
     *
     * <p>EFFECTS: Throws DomainException if lines is empty; otherwise keeps an unmodifiable
     * copy of the lines and no shipping address.
     */
    public OrderDraft(UserId customerId, List<OrderLine> lines) {
        this.customerId = Objects.requireNonNull(customerId, "customerId");
        if (lines == null || lines.isEmpty()) {
            throw new DomainException("Cannot check out an empty cart.");
        }
        this.lines = List.copyOf(lines);
    }

    public UserId customerId() {
        return customerId;
    }

    public List<OrderLine> lines() {
        return lines;
    }

    public Optional<AddressDetails> shippingAddress() {
        return Optional.ofNullable(shippingAddress);
    }

    /**
     * Chooses where the order is sent.
     *
     * <p>REQUIRES: address is one of the customer's own addresses (checked by the caller,
     * which owns the address book).
     * MODIFIES: this.
     */
    public void chooseShippingAddress(AddressDetails address) {
        this.shippingAddress = Objects.requireNonNull(address, "address");
    }

    /** Returns the final amount: the sum of all line totals. */
    public Money total() {
        return lines.stream().map(OrderLine::lineTotal).reduce(Money.ZERO, Money::plus);
    }

    public boolean isReadyToPlace() {
        return shippingAddress != null;
    }
}
