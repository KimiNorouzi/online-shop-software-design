package org.example.service.storage;

import org.example.model.cart.ShoppingCart;
import org.example.model.catalog.Category;
import org.example.model.catalog.CategoryId;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;
import org.example.model.order.OrderDraft;
import org.example.model.user.PasswordResetCode;
import org.example.model.user.Session;
import org.example.model.user.SessionToken;
import org.example.model.user.UserId;

/**
 * Groups every in-memory collection of the application in one place.
 *
 * <p>It is only used when the application is wired together; each service receives just the
 * repositories it needs.
 */
public class InMemoryDataStore {

    private final IdGenerator ids = new IdGenerator();
    private final UserRepository users = new UserRepository();
    private final InMemoryRepository<SessionToken, Session> sessions =
            new InMemoryRepository<>(Session::token);
    private final InMemoryRepository<UserId, PasswordResetCode> resetCodes =
            new InMemoryRepository<>(PasswordResetCode::userId);
    private final InMemoryRepository<CategoryId, Category> categories =
            new InMemoryRepository<>(Category::id);
    private final InMemoryRepository<ProductId, Product> products =
            new InMemoryRepository<>(Product::id);
    private final InMemoryRepository<UserId, ShoppingCart> carts =
            new InMemoryRepository<>(ShoppingCart::owner);
    private final InMemoryRepository<UserId, OrderDraft> drafts =
            new InMemoryRepository<>(OrderDraft::customerId);
    private final OrderRepository orders = new OrderRepository();
    private final PaymentRepository payments = new PaymentRepository();
    private final ReviewRepository reviews = new ReviewRepository();
    private final StockChangeLog stockLog = new StockChangeLog();

    public IdGenerator ids() {
        return ids;
    }

    public UserRepository users() {
        return users;
    }

    public InMemoryRepository<SessionToken, Session> sessions() {
        return sessions;
    }

    public InMemoryRepository<UserId, PasswordResetCode> resetCodes() {
        return resetCodes;
    }

    public InMemoryRepository<CategoryId, Category> categories() {
        return categories;
    }

    public InMemoryRepository<ProductId, Product> products() {
        return products;
    }

    public InMemoryRepository<UserId, ShoppingCart> carts() {
        return carts;
    }

    public InMemoryRepository<UserId, OrderDraft> drafts() {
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
