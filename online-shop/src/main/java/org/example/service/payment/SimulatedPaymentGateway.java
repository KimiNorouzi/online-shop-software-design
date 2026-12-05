package org.example.service.payment;

import java.security.SecureRandom;

import org.example.model.common.Money;

/**
 * A gateway simulator for development and demonstration.
 *
 * <p>It behaves like a bank page: the customer can confirm, cancel, or have the bank decline
 * the payment. Successful payments receive a random 12-digit tracking code.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final int TRACKING_CODE_DIGITS = 12;

    private final SecureRandom random = new SecureRandom();

    @Override
    public GatewayCallback process(PaymentRequest request, GatewayAction customerAction) {
        return switch (customerAction) {
            case CONFIRM -> new GatewayCallback(request.paymentId(), true, request.amount(),
                    newTrackingCode(), "Payment approved.");
            case CANCEL -> new GatewayCallback(request.paymentId(), false, Money.ZERO, null,
                    "Payment cancelled by the customer.");
            case DECLINED_BY_BANK -> new GatewayCallback(request.paymentId(), false,
                    Money.ZERO, null, "Payment declined by the bank.");
        };
    }

    private String newTrackingCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < TRACKING_CODE_DIGITS; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
}
