package org.example.service.repository;

import org.example.model.order.OrderDraft;
import org.example.model.user.UserId;

/**
 * Stores the checkout draft of each customer.
 *
 * <p>Drafts are temporary: they are discarded when the order is placed or checkout is
 * cancelled, so this is the only repository that offers deletion.
 */
public interface OrderDraftRepository extends Repository<UserId, OrderDraft> {

    /** Removes the draft of a customer; returns true if there was one. */
    boolean deleteById(UserId customerId);
}
