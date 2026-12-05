package org.example.service.repository;

import java.util.List;

import org.example.model.catalog.ProductId;
import org.example.model.catalog.StockChange;

/** An append-only log of every stock change. Entries are never edited or removed. */
public interface StockChangeLog {

    /** Appends an entry. */
    void record(StockChange change);

    /** Returns the changes of one product, oldest first. */
    List<StockChange> historyOf(ProductId productId);
}
