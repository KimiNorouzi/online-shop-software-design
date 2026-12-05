package org.example.service.storage;

import org.example.service.repository.CartRepository;
import org.example.service.repository.CategoryRepository;
import org.example.service.repository.IdGenerator;
import org.example.service.repository.OrderDraftRepository;
import org.example.service.repository.OrderRepository;
import org.example.service.repository.PaymentRepository;
import org.example.service.repository.ProductRepository;
import org.example.service.repository.ResetCodeRepository;
import org.example.service.repository.ReviewRepository;
import org.example.service.repository.SessionRepository;
import org.example.service.repository.StockChangeLog;
import org.example.service.repository.UserRepository;

/**
 * Groups every in-memory collection of the application in one place.
 *
 * <p>It is only used when the application is wired together. Its accessors return the
 * repository interfaces, so the services that receive them never learn that the data lives
 * in memory; a database-backed store could replace this class without touching them.
 */
public class InMemoryDataStore {

    private final IdGenerator ids = new SequentialIdGenerator();
    private final UserRepository users = new InMemoryUserRepository();
    private final SessionRepository sessions = new InMemorySessionRepository();
    private final ResetCodeRepository resetCodes = new InMemoryResetCodeRepository();
    private final CategoryRepository categories = new InMemoryCategoryRepository();
    private final ProductRepository products = new InMemoryProductRepository();
    private final CartRepository carts = new InMemoryCartRepository();
    private final OrderDraftRepository drafts = new InMemoryOrderDraftRepository();
    private final OrderRepository orders = new InMemoryOrderRepository();
    private final PaymentRepository payments = new InMemoryPaymentRepository();
    private final ReviewRepository reviews = new InMemoryReviewRepository();
    private final StockChangeLog stockLog = new InMemoryStockChangeLog();

    public IdGenerator ids() {
        return ids;
    }

    public UserRepository users() {
        return users;
    }

    public SessionRepository sessions() {
        return sessions;
    }

    public ResetCodeRepository resetCodes() {
        return resetCodes;
    }

    public CategoryRepository categories() {
        return categories;
    }

    public ProductRepository products() {
        return products;
    }

    public CartRepository carts() {
        return carts;
    }

    public OrderDraftRepository drafts() {
        return drafts;
    }

    public OrderRepository orders() {
        return orders;
    }

    public PaymentRepository payments() {
        return payments;
    }

    public ReviewRepository reviews() {
        return reviews;
    }

    public StockChangeLog stockLog() {
        return stockLog;
    }
}
