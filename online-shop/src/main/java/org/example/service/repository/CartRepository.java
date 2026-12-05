package org.example.service.repository;

import org.example.model.cart.ShoppingCart;
import org.example.model.user.UserId;

/** Stores the shopping cart of each customer, keyed by the owner. */
public interface CartRepository extends Repository<UserId, ShoppingCart> {
}
