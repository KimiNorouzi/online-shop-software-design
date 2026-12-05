package org.example.service.payment.verification;

import java.util.Optional;

import org.example.model.order.Order;
import org.example.model.payment.Payment;
import org.example.service.payment.GatewayCallback;

/**
 * Rejects the payment unless the charged amount, the attempt's amount and the order total
 * are all equal, so a customer can never pay less than the order costs.
 */
public class AmountMatchesRule implements PaymentVerificationRule {

    @Override
    public Optional<String> check(GatewayCallback callback, Payment payment, Order order) {
        boolean matches = callback.paidAmount().equals(payment.amount())
                && payment.amount().equals(order.total());
        return matches
                ? Optional.empty()
                : Optional.of("The paid amount does not match the order total.");
    }
}
