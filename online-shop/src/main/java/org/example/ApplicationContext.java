package org.example;

import java.time.Clock;
import java.util.Objects;

import org.example.service.AccountService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CatalogService;
import org.example.service.CheckoutService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ProductAdminService;
import org.example.service.ProfileService;
import org.example.service.ReviewService;
import org.example.service.StockLedger;
import org.example.service.notification.NotificationOutbox;
import org.example.service.payment.PaymentGateway;
import org.example.service.payment.verification.PaymentVerifier;
import org.example.service.security.PasswordHasher;
import org.example.service.security.Pbkdf2PasswordHasher;
import org.example.service.storage.InMemoryDataStore;

/**
 * Builds the whole application: the in-memory store and every service, connected through
 * their constructors.
 *
 * <p>This is the only place that knows how the parts fit together; the CLI just receives
 * the finished services.
 */
public final class ApplicationContext {

    private final NotificationOutbox outbox;
    private final AuthService authService;
    private final AccountService accountService;
    private final ProfileService profileService;
    private final CatalogService catalogService;
    private final CartService cartService;
    private final CheckoutService checkoutService;
    private final PaymentService paymentService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final InventoryService inventoryService;
    private final ProductAdminService productAdminService;

    private ApplicationContext(Clock clock, PaymentGateway gateway) {
        InMemoryDataStore store = new InMemoryDataStore();
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        outbox = new NotificationOutbox(clock);
        authService = new AuthService(store.users(), store.sessions(), hasher, clock);
        accountService = new AccountService(store.users(), store.resetCodes(), hasher, outbox,
                store.ids(), clock);
        profileService = new ProfileService(authService, store.users(), store.ids());
        catalogService = new CatalogService(store.products(), store.categories(),
                store.reviews());
        cartService = new CartService(authService, store.carts(), store.products());
        checkoutService = new CheckoutService(authService, store.carts(), store.products(),
                store.drafts(), store.orders(), store.ids(), clock);
        StockLedger stockLedger = new StockLedger(store.stockLog(), clock);
        paymentService = new PaymentService(authService, store.orders(), store.payments(),
                store.products(), stockLedger,
                PaymentVerifier.withDefaultRules(store.products()), gateway, store.ids(),
                clock);
        orderService = new OrderService(authService, store.orders(), store.payments(),
                store.users(), clock);
        reviewService = new ReviewService(authService, store.reviews(), store.products(),
                store.orders(), store.ids(), clock);
        inventoryService = new InventoryService(authService, store.products(), stockLedger);
        productAdminService = new ProductAdminService(authService, store.products(),
                store.categories(), stockLedger, store.ids(), clock);
    }

    /** Creates a fully wired, empty application. */
    public static ApplicationContext create(Clock clock, PaymentGateway gateway) {
        return new ApplicationContext(Objects.requireNonNull(clock, "clock"),
                Objects.requireNonNull(gateway, "gateway"));
    }

    public NotificationOutbox outbox() {
        return outbox;
    }

    public AuthService authService() {
        return authService;
    }

    public AccountService accountService() {
        return accountService;
    }

    public ProfileService profileService() {
        return profileService;
    }

    public CatalogService catalogService() {
        return catalogService;
    }

    public CartService cartService() {
        return cartService;
    }

    public CheckoutService checkoutService() {
        return checkoutService;
    }

    public PaymentService paymentService() {
        return paymentService;
    }

    public OrderService orderService() {
        return orderService;
    }

    public ReviewService reviewService() {
        return reviewService;
    }

    public InventoryService inventoryService() {
        return inventoryService;
    }

    public ProductAdminService productAdminService() {
        return productAdminService;
    }
}
