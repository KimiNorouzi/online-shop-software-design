package org.example.service.payment.verification;

import java.util.Optional;

import org.example.model.order.Order;
import org.example.model.payment.Payment;
import org.example.service.payment.GatewayCallback;

/** Rejects the payment when the gateway itself reports that it failed. */
public class GatewayApprovalRule implements PaymentVerificationRule {

    @Override
    public Optional<String> check(GatewayCallback callback, Payment payment, Order order) {
        return callback.successful() ? Optional.empty() : Optional.of(callback.message());
    }
}
