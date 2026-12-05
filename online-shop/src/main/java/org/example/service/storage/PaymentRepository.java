package org.example.service.storage;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.example.model.order.OrderId;
import org.example.model.payment.Payment;
import org.example.model.payment.PaymentId;

/** Stores payment attempts. */
public class PaymentRepository extends InMemoryRepository<PaymentId, Payment> {

    public PaymentRepository() {
        super(Payment::id);
    }

    /** Returns every attempt for one order, oldest first. */
    public List<Payment> findByOrder(OrderId orderId) {
        return findAll(payment -> payment.orderId().equals(orderId)).stream()
                .sorted(Comparator.comparing(Payment::startedAt))
                .toList();
    }

    /** Returns the most recent attempt for one order, if any. */
    public Optional<Payment> findLatestByOrder(OrderId orderId) {
        List<Payment> attempts = findByOrder(orderId);
        return attempts.isEmpty()
                ? Optional.empty()
                : Optional.of(attempts.get(attempts.size() - 1));
    }

    public boolean hasSucceededPayment(OrderId orderId) {
        return exists(payment -> payment.orderId().equals(orderId) && payment.isSucceeded());
    }
}
