package org.example.service.payment;

import java.util.Objects;

import org.example.model.common.Money;
import org.example.model.payment.PaymentId;

/**
 * The result that the payment gateway reports back to the store.
 *
 * <p>The store never trusts this message blindly; {@code PaymentService} verifies it against
 * its own records before changing an order.
 *
 * @param paymentId    the payment attempt the result belongs to
 * @param successful   whether the gateway says the money was transferred
 * @param paidAmount   the amount the gateway charged
 * @param trackingCode the gateway's tracking code (null when unsuccessful)
 * @param message      a human-readable explanation from the gateway
 */
public record GatewayCallback(PaymentId paymentId, boolean successful, Money paidAmount,
        String trackingCode, String message) {

    public GatewayCallback {
        Objects.requireNonNull(paymentId, "paymentId");
        Objects.requireNonNull(paidAmount, "paidAmount");
    }
}
