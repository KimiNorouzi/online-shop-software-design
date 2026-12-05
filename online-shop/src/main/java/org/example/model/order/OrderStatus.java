package org.example.model.order;

import java.util.EnumSet;
import java.util.Set;

/**
 * The life-cycle states of an order and the moves allowed between them.
 *
 * <pre>
 * AWAITING_PAYMENT --(verified payment)--> PAID --> PROCESSING --> SHIPPED --> DELIVERED
 *        |                                  |
 *        +------------> CANCELLED <---------+
 * </pre>
 */
public enum OrderStatus {
    AWAITING_PAYMENT,
    PAID,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    /** Returns the states that may directly follow this one. */
    public Set<OrderStatus> nextStates() {
        return switch (this) {
            case AWAITING_PAYMENT -> EnumSet.of(PAID, CANCELLED);
            case PAID -> EnumSet.of(PROCESSING, CANCELLED);
            case PROCESSING -> EnumSet.of(SHIPPED);
            case SHIPPED -> EnumSet.of(DELIVERED);
            case DELIVERED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
        };
    }

    public boolean canMoveTo(OrderStatus next) {
        return nextStates().contains(next);
    }

    /** Returns true if an order in this state still waits for (another) payment attempt. */
    public boolean isPayable() {
        return this == AWAITING_PAYMENT;
    }

    /** Returns true if an order in this state has been paid successfully. */
    public boolean isPaid() {
        return this == PAID || this == PROCESSING || this == SHIPPED || this == DELIVERED;
    }
}
