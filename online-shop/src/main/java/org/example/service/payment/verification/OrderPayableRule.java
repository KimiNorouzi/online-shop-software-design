package org.example.service.payment.verification;

import java.util.Optional;

import org.example.model.order.Order;
import org.example.model.payment.Payment;
import org.example.service.payment.GatewayCallback;

/** Rejects the payment if the order stopped waiting for payment (for example cancelled). */
public class OrderPayableRule implements PaymentVerificationRule {

    @Override
    public Optional<String> check(GatewayCallback callback, Payment payment, Order order) {
        return order.isPayable()
                ? Optional.empty()
                : Optional.of("The order is no longer waiting for payment.");
    }
}
