package org.example.model.cart;

import org.example.model.catalog.ProductId;
import org.example.model.common.Money;

/**
 * Supplies the current unit price of a product.
 *
 * <p>The cart uses this interface to compute its total without depending on any storage or
 * service class.
 */
@FunctionalInterface
public interface UnitPriceProvider {

    /**
     * Returns the current unit price of a product.
     *
     * <p>REQUIRES: productId refers to an existing product.
     */
    Money unitPriceOf(ProductId productId);
}
