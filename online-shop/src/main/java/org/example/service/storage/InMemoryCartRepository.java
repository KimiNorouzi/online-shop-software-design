package org.example.service.storage;

import org.example.model.cart.ShoppingCart;
import org.example.model.user.UserId;
import org.example.service.repository.CartRepository;

/** In-memory implementation of {@link CartRepository}. */
public class InMemoryCartRepository extends AbstractInMemoryRepository<UserId, ShoppingCart>
        implements CartRepository {

    public InMemoryCartRepository() {
        super(ShoppingCart::owner);
    }
}
