package org.example.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.Stock;
import org.example.model.catalog.StockChange;
import org.example.model.catalog.StockChangeReason;
import org.example.model.common.DomainException;
import org.example.model.common.Quantity;
import org.example.model.user.UserId;
import org.example.service.repository.StockChangeLog;

/**
 * The single place where product stock is changed and the change is written to the stock
 * log.
 *
 * <p>Before this class existed, PaymentService, InventoryService and ProductAdminService
 * each changed stock and built {@link StockChange} entries themselves, so the rules for
 * logging stock lived in three places. Now each of those services keeps its own use case and
 * delegates the stock bookkeeping here (Single Responsibility Principle).
 */
public class StockLedger {

    private final StockChangeLog log;
    private final Clock clock;

    public StockLedger(StockChangeLog log, Clock clock) {
        this.log = Objects.requireNonNull(log, "log");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Logs the stock that a newly created product starts with.
     *
     * <p>MODIFIES: the stock log.
     */
    public void recordInitialStock(Product product, UserId manager) {
        record(product.id(), Stock.EMPTY, product.stock(), StockChangeReason.INITIAL_STOCK,
                manager);
    }

    /**
     * Removes sold units from a product's stock after a verified payment.
     *
     * <p>MODIFIES: the product and the stock log.
     * EFFECTS: Throws DomainException if the product is inactive or the stock does not cover
     * quantity; otherwise reduces the stock, counts the sale and logs it without a manager.
     */
    public void sell(Product product, Quantity quantity) {
        Stock before = product.stock();
        product.recordSale(quantity);
        record(product.id(), before, product.stock(), StockChangeReason.ORDER_PAYMENT, null);
    }

    /**
     * Increases (positive delta) or decreases (negative delta) a product's stock by hand.
     *
     * <p>MODIFIES: the product and the stock log.
     * EFFECTS: Throws DomainException if delta is zero or the stock would drop below zero, in
     * which case nothing changes. Otherwise applies and logs the change.
     */
    public void adjust(Product product, int delta, UserId manager) {
        if (delta == 0) {
            throw new DomainException("The stock change must not be zero.");
        }
        Stock before = product.stock();
        if (delta > 0) {
            product.increaseStock(new Quantity(delta));
        } else {
            product.decreaseStock(new Quantity(-delta));
        }
        StockChangeReason reason = delta > 0
                ? StockChangeReason.MANUAL_INCREASE
                : StockChangeReason.MANUAL_DECREASE;
        record(product.id(), before, product.stock(), reason, manager);
    }

    /**
     * Sets a product's stock to a new value while editing the product.
     *
     * <p>MODIFIES: the product and, if the value differs, the stock log.
     */
    public void replace(Product product, Stock newStock, UserId manager) {
        Stock before = product.stock();
        if (before.equals(newStock)) {
            return;
        }
        product.replaceStock(newStock);
        record(product.id(), before, newStock, StockChangeReason.MANUAL_EDIT, manager);
    }

    /** Returns the logged stock changes of one product, oldest first. */
    public List<StockChange> historyOf(ProductId productId) {
        return log.historyOf(productId);
    }

    private void record(ProductId productId, Stock before, Stock after,
            StockChangeReason reason, UserId manager) {
        log.record(new StockChange(productId, before, after, reason, manager,
                LocalDateTime.now(clock)));
    }
}
