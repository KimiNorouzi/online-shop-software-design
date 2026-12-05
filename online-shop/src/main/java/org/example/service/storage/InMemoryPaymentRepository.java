package org.example.service.storage;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.example.model.order.OrderId;
import org.example.model.payment.Payment;
import org.example.model.payment.PaymentId;
import org.example.service.repository.PaymentRepository;

/** Stores payment attempts. */
public class InMemoryPaymentRepository extends AbstractInMemoryRepository<PaymentId, Payment>
        implements PaymentRepository {

    public InMemoryPaymentRepository() {
        super(Payment::id);
    }

    /** Returns every attempt for one order, oldest first. */
    @Override
    public List<Payment> findByOrder(OrderId orderId) {
        return store.findAll(payment -> payment.orderId().equals(orderId)).stream()
                .sorted(Comparator.comparing(Payment::startedAt))
                .toList();
    }

    /** Returns the most recent attempt for one order, if any. */
    @Override
    public Optional<Payment> findLatestByOrder(OrderId orderId) {
        List<Payment> attempts = findByOrder(orderId);
        return attempts.isEmpty()
                ? Optional.empty()
                : Optional.of(attempts.get(attempts.size() - 1));
    }

    @Override
    public boolean hasSucceededPayment(OrderId orderId) {
        return store.exists(payment -> payment.orderId().equals(orderId) && payment.isSucceeded());
    }
}
