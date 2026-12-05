package org.example.service.dto;

import java.util.Optional;

import org.example.model.order.Order;
import org.example.model.payment.PaymentStatus;

/**
 * An order as shown in the management panel.
 *
 * <p>Payment information is limited to what a manager needs: the status of the latest
 * attempt and a masked tracking code. Full gateway data is never shown.
 *
 * @param order               the order
 * @param customerName        the name of the customer who placed it
 * @param latestPayment       the status of the latest payment attempt, if any
 * @param maskedTrackingCode  the masked tracking code of the successful payment, or "-"
 * @param paymentAttempts     the number of payment attempts
 */
public record ManagedOrderView(Order order, String customerName,
        Optional<PaymentStatus> latestPayment, String maskedTrackingCode,
        int paymentAttempts) {
}
