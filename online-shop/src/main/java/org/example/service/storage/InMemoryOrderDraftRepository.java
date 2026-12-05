package org.example.service.storage;

import org.example.model.order.OrderDraft;
import org.example.model.user.UserId;
import org.example.service.repository.OrderDraftRepository;

/** In-memory implementation of {@link OrderDraftRepository}. */
public class InMemoryOrderDraftRepository extends InMemoryRepository<UserId, OrderDraft> implements OrderDraftRepository {

    public InMemoryOrderDraftRepository() {
        super(OrderDraft::customerId);
    }
}
