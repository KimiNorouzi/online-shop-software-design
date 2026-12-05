package org.example.model.order;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.example.model.catalog.ProductId;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.user.AddressDetails;
import org.example.model.user.UserId;

/**
 * A placed order of a customer.
 *
 * <p>The lines, shipping address and total are fixed when the order is placed and never
 * change afterwards; only the status moves forward through {@link OrderStatus}.
 *
 * <p>Representation invariant: {@code lines} is a non-empty unmodifiable list,
 * {@code total} equals the sum of the line totals, and {@code paidAt} is non-null whenever
 * the status is a paid state (PAID, PROCESSING, SHIPPED or DELIVERED).
 */
public class Order {

    private final OrderId id;
    private final UserId customerId;
    private final List<OrderLine> lines;
    private final AddressDetails shippingAddress;
    private final Money total;
    private final LocalDateTime placedAt;
    private OrderStatus status;
    private LocalDateTime paidAt;
    private LocalDateTime updatedAt;

    private Order(OrderId id, OrderDraft draft, LocalDateTime placedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.customerId = draft.customerId();
        this.lines = draft.lines();
        this.shippingAddress = draft.shippingAddress()
                .orElseThrow(() -> new DomainException("Choose a shipping address first."));
        this.total = draft.total();
        this.placedAt = Objects.requireNonNull(placedAt, "placedAt");
        this.updatedAt = placedAt;
        this.status = OrderStatus.AWAITING_PAYMENT;
        checkRep();
    }

    /**
     * Places an order from a completed draft.
     *
     * <p>REQUIRES: id, draft and placedAt are non-null.
     * EFFECTS: Throws DomainException if the draft has no shipping address; otherwise returns
     * an order in state AWAITING_PAYMENT with the draft's lines, address and total.
     */
    public static Order place(OrderId id, OrderDraft draft, LocalDateTime placedAt) {
        Objects.requireNonNull(draft, "draft");
        return new Order(id, draft, placedAt);
    }

    public OrderId id() {
        return id;
    }

    public UserId customerId() {
        return customerId;
    }

    public List<OrderLine> lines() {
        return lines;
    }

    public AddressDetails shippingAddress() {
        return shippingAddress;
    }

    public Money total() {
        return total;
    }

    public OrderStatus status() {
        return status;
    }

    public LocalDateTime placedAt() {
        return placedAt;
    }

    public LocalDateTime updatedAt() {
        return updatedAt;
    }

    public Optional<LocalDateTime> paidAt() {
        return Optional.ofNullable(paidAt);
    }

    public boolean belongsTo(UserId userId) {
        return customerId.equals(userId);
    }

    public boolean isPayable() {
        return status.isPayable();
    }

    public boolean contains(ProductId productId) {
        return lines.stream().anyMatch(line -> line.productId().equals(productId));
    }

    /** Returns the total number of units over all lines. */
    public int unitCount() {
        return lines.stream().mapToInt(line -> line.quantity().value()).sum();
    }

    /**
     * Marks the order as paid after a verified payment.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the order is not awaiting payment (for example it is
     * already paid); otherwise the status becomes PAID and paidAt is recorded.
     */
    public void markPaid(LocalDateTime now) {
        if (!status.isPayable()) {
            throw new DomainException("Order " + id + " cannot be paid in state " + status + ".");
        }
        status = OrderStatus.PAID;
        paidAt = Objects.requireNonNull(now, "now");
        updatedAt = now;
        checkRep();
    }

    /**
     * Moves the order to a new state on a manager's request.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if next is PAID (only a verified payment can set it) or
     * if the move is not allowed from the current state; otherwise sets the status.
     */
    public void moveTo(OrderStatus next, LocalDateTime now) {
        Objects.requireNonNull(next, "next");
        if (next == OrderStatus.PAID) {
            throw new DomainException("Only a verified payment can mark an order as paid.");
        }
        if (!status.canMoveTo(next)) {
            throw new DomainException(
                    "Order cannot move from " + status + " to " + next + ".");
        }
        status = next;
        updatedAt = Objects.requireNonNull(now, "now");
        checkRep();
    }

    private void checkRep() {
        assert !lines.isEmpty() : "order without lines";
        Money sum = lines.stream().map(OrderLine::lineTotal).reduce(Money.ZERO, Money::plus);
        assert sum.equals(total) : "total does not match lines";
        assert !status.isPaid() || paidAt != null : "paid order without payment time";
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Order order && id.equals(order.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
