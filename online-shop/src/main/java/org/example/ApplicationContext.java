package org.example;

import java.time.Clock;
import java.util.Objects;

import org.example.service.AccessGuard;
import org.example.service.AuthService;
import org.example.service.Authenticator;
import org.example.service.CartService;
import org.example.service.CatalogService;
import org.example.service.CheckoutService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordRecoveryService;
import org.example.service.PaymentService;
import org.example.service.ProductAdminService;
import org.example.service.ProfileService;
import org.example.service.RegistrationService;
import org.example.service.ReviewService;
import org.example.service.StockLedger;
import org.example.service.notification.NotificationOutbox;
import org.example.service.notification.SentNotifications;
import org.example.service.payment.PaymentGateway;
import org.example.service.payment.verification.PaymentVerifier;
import org.example.service.security.CodeGenerator;
import org.example.service.security.PasswordHasher;
import org.example.service.security.Pbkdf2PasswordHasher;
import org.example.service.security.SecureCodeGenerator;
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
    private final RegistrationService registrationService;
    private final PasswordRecoveryService passwordRecoveryService;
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
        CodeGenerator codes = new SecureCodeGenerator();
        outbox = new NotificationOutbox(clock);
        authService = new AuthService(store.users(), store.sessions(), hasher, codes,
                clock);
        AccessGuard guard = authService;
        registrationService = new RegistrationService(store.users(), hasher, store.ids(),
                clock);
        passwordRecoveryService = new PasswordRecoveryService(store.users(),
                store.resetCodes(), hasher, outbox, codes, clock);
        profileService = new ProfileService(guard, store.users(), store.ids());
        catalogService = new CatalogService(store.products(), store.categories(),
                store.reviews());
        cartService = new CartService(guard, store.carts(), store.products());
        checkoutService = new CheckoutService(guard, store.carts(), store.products(),
                store.drafts(), store.orders(), store.ids(), clock);
        StockLedger stockLedger = new StockLedger(store.stockLog(), clock);
        paymentService = new PaymentService(guard, store.orders(), store.payments(),
                store.products(), stockLedger,
                PaymentVerifier.withDefaultRules(store.products()), gateway, store.ids(),
                clock);
        orderService = new OrderService(guard, store.orders(), store.payments(),
                store.users(), clock);
        reviewService = new ReviewService(guard, store.reviews(), store.products(),
                store.orders(), store.ids(), clock);
        inventoryService = new InventoryService(guard, store.products(), stockLedger);
        productAdminService = new ProductAdminService(guard, store.products(),
                store.categories(), stockLedger, store.ids(), clock);
    }

    /** Creates a fully wired, empty application. */
    public static ApplicationContext create(Clock clock, PaymentGateway gateway) {
        return new ApplicationContext(Objects.requireNonNull(clock, "clock"),
                Objects.requireNonNull(gateway, "gateway"));
    }

    /** Returns read access to the simulated e-mail and SMS messages. */
    public SentNotifications sentNotifications() {
        return outbox;
    }

    /** Returns the login and logout operations, the only part of AuthService the CLI needs. */
    public Authenticator authenticator() {
        return authService;
    }

    public RegistrationService registrationService() {
        return registrationService;
    }

    public PasswordRecoveryService passwordRecoveryService() {
        return passwordRecoveryService;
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
