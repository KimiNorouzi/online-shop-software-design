package org.example.service.storage;

import org.example.model.order.OrderDraft;
import org.example.model.user.UserId;
import org.example.service.repository.OrderDraftRepository;

/** In-memory implementation of {@link OrderDraftRepository}. */
public class InMemoryOrderDraftRepository extends AbstractInMemoryRepository<UserId, OrderDraft>
        implements OrderDraftRepository {

    public InMemoryOrderDraftRepository() {
        super(OrderDraft::customerId);
    }

    @Override
    public boolean deleteById(UserId customerId) {
        return store.remove(customerId);
    }
}
