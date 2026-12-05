package org.example.service.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.example.model.catalog.ProductId;
import org.example.model.catalog.StockChange;
import org.example.service.repository.StockChangeLog;

/** An append-only, in-memory log of every stock change. Entries are never edited. */
public class InMemoryStockChangeLog implements StockChangeLog {

    private final List<StockChange> entries = new ArrayList<>();

    /**
     * Appends an entry.
     *
     * <p>MODIFIES: this.
     */
    @Override
    public void record(StockChange change) {
        entries.add(Objects.requireNonNull(change, "change"));
    }

    /** Returns the changes of one product, oldest first. */
    @Override
    public List<StockChange> historyOf(ProductId productId) {
        return entries.stream().filter(change -> change.productId().equals(productId)).toList();
    }

    public List<StockChange> all() {
        return List.copyOf(entries);
    }
}
