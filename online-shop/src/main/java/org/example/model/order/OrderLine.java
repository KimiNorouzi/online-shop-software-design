package org.example.model.order;

import java.util.Objects;

import org.example.model.catalog.ProductId;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;

/**
 * One line of an order, frozen at checkout time.
 *
 * <p>The product name and unit price are copied from the catalogue, so later price changes
 * or deactivation of the product do not alter past orders.
 *
 * @param productId   the ordered product
 * @param productName the product name at checkout time
 * @param unitPrice   the unit price at checkout time
 * @param quantity    the ordered number of units
 */
public record OrderLine(ProductId productId, String productName, Money unitPrice,
        Quantity quantity) {

    public OrderLine {
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(quantity, "quantity");
        if (productName == null || productName.isBlank()) {
            throw new DomainException("Order line needs a product name.");
        }
    }

    /** Returns unit price times quantity. */
    public Money lineTotal() {
        return unitPrice.times(quantity);
    }
}
