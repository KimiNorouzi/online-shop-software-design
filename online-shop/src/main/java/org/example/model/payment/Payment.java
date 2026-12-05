package org.example.model.payment;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.order.OrderId;

/**
 * One attempt to pay an order through the payment gateway.
 *
 * <p>An order may have several attempts (for example a failed one followed by a successful
 * one). Each attempt starts as PENDING and is completed exactly once, as SUCCEEDED or
 * FAILED; a completed attempt can never be completed again, so a successful payment cannot
 * be registered twice.
 *
 * <p>Representation invariant: {@code trackingCode} is non-null exactly when the status is
 * SUCCEEDED, and {@code completedAt} is null exactly when the status is PENDING.
 */
public class Payment {

    private static final int VISIBLE_TRACKING_DIGITS = 4;

    private final PaymentId id;
    private final OrderId orderId;
    private final Money amount;
    private final LocalDateTime startedAt;
    private PaymentStatus status;
    private String trackingCode;
    private String failureReason;
    private LocalDateTime completedAt;

    private Payment(PaymentId id, OrderId orderId, Money amount, LocalDateTime startedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.orderId = Objects.requireNonNull(orderId, "orderId");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.startedAt = Objects.requireNonNull(startedAt, "startedAt");
        this.status = PaymentStatus.PENDING;
        checkRep();
    }

    /**
     * Starts a new payment attempt for the amount fixed by the system.
     *
     * <p>REQUIRES: amount equals the order total (ensured by the caller).
     * EFFECTS: Returns a PENDING payment.
     */
    public static Payment start(PaymentId id, OrderId orderId, Money amount,
            LocalDateTime startedAt) {
        return new Payment(id, orderId, amount, startedAt);
    }

    public PaymentId id() {
        return id;
    }

    public OrderId orderId() {
        return orderId;
    }

    public Money amount() {
        return amount;
    }

    public PaymentStatus status() {
        return status;
    }

    public LocalDateTime startedAt() {
        return startedAt;
    }

    public Optional<LocalDateTime> completedAt() {
        return Optional.ofNullable(completedAt);
    }

    public Optional<String> failureReason() {
        return Optional.ofNullable(failureReason);
    }

    public boolean isPending() {
        return status == PaymentStatus.PENDING;
    }

    public boolean isSucceeded() {
        return status == PaymentStatus.SUCCEEDED;
    }

    /**
     * Returns the gateway tracking code with all but the last four characters hidden.
     *
     * <p>This is the form used in management screens, where the full code is not needed.
     */
    public String maskedTrackingCode() {
        if (trackingCode == null) {
            return "-";
        }
        int visibleFrom = Math.max(0, trackingCode.length() - VISIBLE_TRACKING_DIGITS);
        return "*".repeat(visibleFrom) + trackingCode.substring(visibleFrom);
    }

    /**
     * Completes the attempt as successful.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the attempt is not PENDING (for example it already
     * succeeded) or the tracking code is blank; otherwise the status becomes SUCCEEDED.
     */
    public void markSucceeded(String gatewayTrackingCode, LocalDateTime now) {
        requirePending();
        if (gatewayTrackingCode == null || gatewayTrackingCode.isBlank()) {
            throw new DomainException("A successful payment needs a tracking code.");
        }
        this.trackingCode = gatewayTrackingCode;
        complete(PaymentStatus.SUCCEEDED, now);
    }

    /**
     * Completes the attempt as failed.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the attempt is not PENDING; otherwise the status
     * becomes FAILED and reason is stored. A failed attempt never marks the order as paid.
     */
    public void markFailed(String reason, LocalDateTime now) {
        requirePending();
        this.failureReason = reason == null || reason.isBlank() ? "Payment failed." : reason;
        complete(PaymentStatus.FAILED, now);
    }

    private void requirePending() {
        if (!isPending()) {
            throw new DomainException(
                    "Payment " + id + " has already been completed as " + status + ".");
        }
    }

    private void complete(PaymentStatus finalStatus, LocalDateTime now) {
        this.status = finalStatus;
        this.completedAt = Objects.requireNonNull(now, "now");
        checkRep();
    }

    private void checkRep() {
        assert (trackingCode != null) == (status == PaymentStatus.SUCCEEDED)
                : "tracking code state";
        assert (completedAt == null) == (status == PaymentStatus.PENDING)
                : "completion time state";
    }
}
