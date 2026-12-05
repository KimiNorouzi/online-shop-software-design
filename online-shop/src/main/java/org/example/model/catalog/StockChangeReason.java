package org.example.model.catalog;

/** Why the stock of a product changed. */
public enum StockChangeReason {
    INITIAL_STOCK,
    MANUAL_INCREASE,
    MANUAL_DECREASE,
    MANUAL_EDIT,
    ORDER_PAYMENT
}
