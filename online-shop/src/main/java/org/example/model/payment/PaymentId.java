package org.example.model.payment;

import org.example.model.common.DomainException;

/**
 * The identity of a payment attempt.
 *
 * @param value the textual identifier, for example {@code PAY-1001}
 */
public record PaymentId(String value) {

    public PaymentId {
        if (value == null || value.isBlank()) {
            throw new DomainException("Payment id is required.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
