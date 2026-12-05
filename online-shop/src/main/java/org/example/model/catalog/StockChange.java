package org.example.model.catalog;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.example.model.user.UserId;

/**
 * An immutable log entry that records one change of a product's stock.
 *
 * @param productId     the product whose stock changed
 * @param previousStock the stock before the change
 * @param newStock      the stock after the change
 * @param reason        why the stock changed
 * @param changedBy     the manager who made the change, or null for a system change
 * @param changedAt     when the change happened
 */
public record StockChange(
        ProductId productId,
        Stock previousStock,
        Stock newStock,
        StockChangeReason reason,
        UserId changedBy,
        LocalDateTime changedAt) {

    public StockChange {
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(previousStock, "previousStock");
        Objects.requireNonNull(newStock, "newStock");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(changedAt, "changedAt");
    }

    /** Returns the signed difference between the new and the previous stock. */
    public int delta() {
        return newStock.units() - previousStock.units();
    }

    public Optional<UserId> changedByUser() {
        return Optional.ofNullable(changedBy);
    }
}
