package org.example.service.dto;

import org.example.model.catalog.ProductId;
import org.example.model.common.Money;
import org.example.model.common.Quantity;

/**
 * One cart line as shown to the customer, priced with the current catalogue price.
 *
 * @param productId   the product
 * @param productName the product name
 * @param unitPrice   the current unit price
 * @param quantity    the number of units in the cart
 * @param lineTotal   unit price times quantity
 * @param available   false if the product was deactivated or lacks stock since it was added
 */
public record CartLineView(ProductId productId, String productName, Money unitPrice,
        Quantity quantity, Money lineTotal, boolean available) {
}
