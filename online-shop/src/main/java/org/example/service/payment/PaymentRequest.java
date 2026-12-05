package org.example.service.payment;

import java.util.Objects;

import org.example.model.common.Money;
import org.example.model.order.OrderId;
import org.example.model.payment.PaymentId;

/**
 * What the store sends to the payment gateway to start a payment.
 *
 * <p>The amount is always taken from the order by the system; there is no way for the
 * customer to supply it.
 *
 * @param paymentId the payment attempt
 * @param orderId   the order being paid
 * @param amount    the amount to charge
 */
public record PaymentRequest(PaymentId paymentId, OrderId orderId, Money amount) {

    public PaymentRequest {
        Objects.requireNonNull(paymentId, "paymentId");
        Objects.requireNonNull(orderId, "orderId");
        Objects.requireNonNull(amount, "amount");
    }
}
