package org.example.service.payment.verification;

import java.util.Optional;

import org.example.model.order.Order;
import org.example.model.payment.Payment;
import org.example.service.payment.GatewayCallback;

/**
 * One check that a gateway report must pass before an order is marked as paid.
 *
 * <p>New checks (for example a fraud limit) are added by writing a new implementation and
 * registering it with {@link PaymentVerifier}; no existing class has to change
 * (Open/Closed Principle).
 */
@FunctionalInterface
public interface PaymentVerificationRule {

    /**
     * Checks a gateway report.
     *
     * <p>EFFECTS: Returns the reason for rejecting the payment, or empty if this rule
     * accepts it. Never changes any data.
     */
    Optional<String> check(GatewayCallback callback, Payment payment, Order order);
}
