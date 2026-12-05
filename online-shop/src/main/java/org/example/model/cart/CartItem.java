package org.example.model.cart;

import java.util.Objects;

import org.example.model.catalog.ProductId;
import org.example.model.common.Quantity;

/**
 * One line of a shopping cart: a product and how many units of it the customer wants.
 *
 * <p>The line has no price. Prices are always read from the catalogue by the system, so a
 * price typed by the user can never enter the cart.
 *
 * @param productId the chosen product
 * @param quantity  the requested number of units
 */
public record CartItem(ProductId productId, Quantity quantity) {

    public CartItem {
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(quantity, "quantity");
    }
}
