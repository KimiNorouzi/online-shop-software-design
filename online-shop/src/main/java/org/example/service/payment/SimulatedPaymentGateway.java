package org.example.service.payment;

import java.util.Objects;

import org.example.model.common.Money;
import org.example.service.security.CodeGenerator;
import org.example.service.security.SecureCodeGenerator;

/**
 * A gateway simulator for development and demonstration.
 *
 * <p>It behaves like a bank page: the customer can confirm, cancel, or have the bank decline
 * the payment. Successful payments receive a random 12-digit tracking code.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final int TRACKING_CODE_DIGITS = 12;

    private final CodeGenerator codes;

    /** Creates a simulator that uses secure random tracking codes. */
    public SimulatedPaymentGateway() {
        this(new SecureCodeGenerator());
    }

    public SimulatedPaymentGateway(CodeGenerator codes) {
        this.codes = Objects.requireNonNull(codes, "codes");
    }

    @Override
    public GatewayCallback process(PaymentRequest request, GatewayAction customerAction) {
        return switch (customerAction) {
            case CONFIRM -> new GatewayCallback(request.paymentId(), true, request.amount(),
                    codes.digits(TRACKING_CODE_DIGITS), "Payment approved.");
            case CANCEL -> new GatewayCallback(request.paymentId(), false, Money.ZERO, null,
                    "Payment cancelled by the customer.");
            case DECLINED_BY_BANK -> new GatewayCallback(request.paymentId(), false,
                    Money.ZERO, null, "Payment declined by the bank.");
        };
    }
}
