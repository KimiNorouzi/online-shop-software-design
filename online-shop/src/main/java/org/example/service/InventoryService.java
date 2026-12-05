package org.example.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.Stock;
import org.example.model.catalog.StockChange;
import org.example.model.catalog.StockChangeReason;
import org.example.model.common.DomainException;
import org.example.model.common.Quantity;
import org.example.model.user.SessionToken;
import org.example.model.user.User;
import org.example.service.exception.NotFoundException;
import org.example.service.storage.InMemoryRepository;
import org.example.service.storage.StockChangeLog;

/**
 * Lets managers inspect and change the warehouse stock.
 *
 * <p>Covers user stories 28 (view stock) and 29 (change stock). Every change is written to
 * the stock log together with the manager who made it.
 */
public class InventoryService {

    private final AuthService auth;
    private final InMemoryRepository<ProductId, Product> products;
    private final StockChangeLog stockLog;
    private final Clock clock;

    public InventoryService(AuthService auth, InMemoryRepository<ProductId, Product> products,
            StockChangeLog stockLog, Clock clock) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.products = Objects.requireNonNull(products, "products");
        this.stockLog = Objects.requireNonNull(stockLog, "stockLog");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Returns every product (active or not) with its current stock, ordered by id.
     *
     * <p>EFFECTS: Throws AccessDeniedException if the user is not a manager. The values are
     * read at call time, so they are always up to date.
     */
    public List<Product> stockOverview(SessionToken managerToken) {
        auth.requireManager(managerToken);
        return products.findAll().stream()
                .sorted(Comparator.comparing(product -> product.id().value()))
                .toList();
    }

    /**
     * Increases (positive delta) or decreases (negative delta) the stock of a product.
     *
     * <p>MODIFIES: the product and the stock log.
     * EFFECTS: Throws AccessDeniedException for non-managers, NotFoundException if the
     * product does not exist, and DomainException if delta is zero or the stock would drop
     * below zero (in which case nothing changes). Otherwise applies the change, logs it with
     * the manager's id and returns the product.
     */
    public Product adjustStock(SessionToken managerToken, ProductId productId, int delta) {
        User manager = auth.requireManager(managerToken);
        Product product = products.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product " + productId
                        + " was not found."));
        if (delta == 0) {
            throw new DomainException("The stock change must not be zero.");
        }
        Stock before = product.stock();
        StockChangeReason reason;
        if (delta > 0) {
            product.increaseStock(new Quantity(delta));
            reason = StockChangeReason.MANUAL_INCREASE;
        } else {
            product.decreaseStock(new Quantity(-delta));
            reason = StockChangeReason.MANUAL_DECREASE;
        }
        stockLog.record(new StockChange(productId, before, product.stock(), reason,
                manager.id(), LocalDateTime.now(clock)));
        return product;
    }

    /** Returns the logged stock changes of one product, oldest first. */
    public List<StockChange> stockHistory(SessionToken managerToken, ProductId productId) {
        auth.requireManager(managerToken);
        if (!products.existsById(productId)) {
            throw new NotFoundException("Product " + productId + " was not found.");
        }
        return stockLog.historyOf(productId);
    }
}
