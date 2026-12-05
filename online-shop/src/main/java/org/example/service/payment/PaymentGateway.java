package org.example.service.payment;

/**
 * An external payment gateway (a bank's online payment page).
 *
 * <p>The store depends only on this interface, so the simulated gateway used in this phase
 * can later be replaced by a real one without changing {@code PaymentService}.
 */
public interface PaymentGateway {

    /**
     * Processes a payment request.
     *
     * <p>REQUIRES: request is non-null.
     * EFFECTS: Returns the gateway's report of the outcome; it never changes store data.
     */
    GatewayCallback process(PaymentRequest request, GatewayAction customerAction);
}
