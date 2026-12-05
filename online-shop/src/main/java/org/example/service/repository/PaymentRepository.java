package org.example.service.repository;

import java.util.List;
import java.util.Optional;

import org.example.model.order.OrderId;
import org.example.model.payment.Payment;
import org.example.model.payment.PaymentId;

/** Stores payment attempts. */
public interface PaymentRepository extends Repository<PaymentId, Payment> {

    /** Returns every attempt for one order, oldest first. */
    List<Payment> findByOrder(OrderId orderId);

    /** Returns the most recent attempt for one order, if any. */
    Optional<Payment> findLatestByOrder(OrderId orderId);

    boolean hasSucceededPayment(OrderId orderId);
}
