package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.util.List;

import org.example.ApplicationContext;
import org.example.model.catalog.CategoryId;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductDetails;
import org.example.model.catalog.ProductFilter;
import org.example.model.catalog.SearchQuery;
import org.example.model.catalog.SortOption;
import org.example.model.catalog.Stock;
import org.example.model.catalog.StockChangeReason;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.order.Order;
import org.example.model.order.OrderStatus;
import org.example.model.payment.Payment;
import org.example.model.payment.PaymentStatus;
import org.example.model.review.Rating;
import org.example.model.review.ReviewText;
import org.example.model.user.AddressDetails;
import org.example.model.user.AddressId;
import org.example.model.user.PhoneNumber;
import org.example.model.user.PostalCode;
import org.example.model.user.SessionToken;
import org.example.service.dto.RegistrationRequest;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.AuthenticationException;
import org.example.service.exception.ConflictException;
import org.example.service.exception.NotFoundException;
import org.example.service.payment.GatewayAction;
import org.example.service.payment.GatewayCallback;
import org.example.service.payment.PaymentGateway;
import org.example.service.payment.PaymentRequest;
import org.example.service.payment.SimulatedPaymentGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Runs the main use cases end to end through the service layer. */
class ShopServicesTest {

    private RecordingGateway gateway;
    private ApplicationContext app;
    private SessionToken manager;
    private SessionToken customer;
    private CategoryId books;
    private Product book;

    @BeforeEach
    void setUp() {
        gateway = new RecordingGateway();
        app = ApplicationContext.create(Clock.systemDefaultZone(), gateway);
        app.registrationService().createManager(
                new RegistrationRequest("Manager", "boss@shop.ir", "", "Boss12345"));
        app.registrationService().register(
                new RegistrationRequest("Sara Karimi", "sara@example.com", "", "Sara12345"));
        manager = app.authenticator().login("boss@shop.ir", "Boss12345").token();
        customer = app.authenticator().login("sara@example.com", "Sara12345").token();
        books = app.productAdminService().createCategory(manager, "Books", "").id();
        book = app.productAdminService().createProduct(manager,
                new ProductDetails("Clean Code", "", "Prentice Hall", List.of()),
                Money.of(1_000), new Stock(3), books);
    }

    @Test
    void duplicateEmailIsRejected() {
        assertThrows(ConflictException.class, () -> app.registrationService().register(
                new RegistrationRequest("Other", "SARA@example.com", "", "Other1234")));
    }

    @Test
    void passwordIsStoredOnlyAsHash() {
        var profile = app.profileService().viewProfile(customer);
        assertFalse(profile.toString().contains("Sara12345"));
    }

    @Test
    void wrongPasswordAndEmptyFieldsFailLogin() {
        assertThrows(AuthenticationException.class,
                () -> app.authenticator().login("sara@example.com", "wrong1234"));
        assertThrows(AuthenticationException.class, () -> app.authenticator().login("", ""));
    }

    @Test
    void loggedOutTokenCannotReachPrivateData() {
        app.authenticator().logout(customer);
        assertThrows(AuthenticationException.class,
                () -> app.profileService().viewProfile(customer));
        assertThrows(AuthenticationException.class, () -> app.cartService().viewCart(customer));
    }

    @Test
    void passwordCanBeResetWithTheSentCode() {
        app.passwordRecoveryService().requestPasswordReset("sara@example.com");
        String body = app.sentNotifications().latestFor("sara@example.com").orElseThrow().body();
        String code = body.replaceAll("\\D+", " ").trim().split(" ")[0];
        app.passwordRecoveryService().resetPassword("sara@example.com", code, "NewPass123");
        app.authenticator().login("sara@example.com", "NewPass123");
        assertThrows(DomainException.class, () -> app.passwordRecoveryService()
                .resetPassword("sara@example.com", code, "Again1234"));
        assertThrows(NotFoundException.class,
                () -> app.passwordRecoveryService().requestPasswordReset("nobody@example.com"));
    }

    @Test
    void cartRespectsStockAndComputesTotal() {
        app.cartService().addToCart(customer, book.id(), new Quantity(2));
        assertThrows(DomainException.class,
                () -> app.cartService().addToCart(customer, book.id(), new Quantity(2)));
        var cart = app.cartService().viewCart(customer);
        assertEquals(Money.of(2_000), cart.total());
        assertEquals(Money.ZERO, app.cartService().clearCart(customer).total());
    }

    @Test
    void checkoutNeedsANonEmptyCartAndOwnAddress() {
        assertThrows(DomainException.class, () -> app.checkoutService().startCheckout(customer));
        app.cartService().addToCart(customer, book.id(), Quantity.ONE);
        app.checkoutService().startCheckout(customer);
        assertThrows(DomainException.class, () -> app.checkoutService()
                .chooseShippingAddress(customer, new AddressId("A-999")));
    }

    @Test
    void failedPaymentKeepsOrderUnpaidAndRetryCanSucceed() {
        Order order = placeOrder(2);
        Payment failed = app.paymentService().payOrder(customer, order.id(), GatewayAction.CANCEL);
        assertEquals(PaymentStatus.FAILED, failed.status());
        assertEquals(OrderStatus.AWAITING_PAYMENT, order.status());
        assertEquals(3, book.stock().units());

        Payment paid = app.paymentService().payOrder(customer, order.id(), GatewayAction.CONFIRM);
        assertEquals(PaymentStatus.SUCCEEDED, paid.status());
        assertEquals(OrderStatus.PAID, order.status());
        assertEquals(1, book.stock().units());
        assertThrows(DomainException.class,
                () -> app.paymentService().startPayment(customer, order.id()));
    }

    @Test
    void successfulPaymentIsNotRegisteredTwice() {
        Order order = placeOrder(1);
        app.paymentService().payOrder(customer, order.id(), GatewayAction.CONFIRM);
        assertThrows(ConflictException.class,
                () -> app.paymentService().completePayment(gateway.lastCallback));
    }

    @Test
    void paymentWithWrongAmountIsRejected() {
        Order order = placeOrder(1);
        PaymentRequest request = app.paymentService().startPayment(customer, order.id());
        GatewayCallback forged = new GatewayCallback(request.paymentId(), true, Money.of(1),
                "123456789012", "ok");
        Payment result = app.paymentService().completePayment(forged);
        assertEquals(PaymentStatus.FAILED, result.status());
        assertEquals(OrderStatus.AWAITING_PAYMENT, order.status());
    }

    @Test
    void onlyBuyersCanReviewAndRatingsAreAveraged() {
        assertThrows(DomainException.class,
                () -> app.reviewService().rateProduct(customer, book.id(), new Rating(5)));
        Order order = placeOrder(1);
        app.paymentService().payOrder(customer, order.id(), GatewayAction.CONFIRM);
        app.reviewService().rateProduct(customer, book.id(), new Rating(5));
        app.reviewService().rateProduct(customer, book.id(), new Rating(3));
        app.reviewService().commentOnProduct(customer, book.id(), new ReviewText("Useful"));
        assertEquals(3.0, book.averageRating());
        var reviews = app.reviewService().productReviews(book.id());
        assertEquals(1, reviews.size());
        assertEquals("Sara K.", reviews.get(0).authorName().value());
    }

    @Test
    void customersCannotUseManagementOperations() {
        assertThrows(AccessDeniedException.class,
                () -> app.inventoryService().stockOverview(customer));
        assertThrows(AccessDeniedException.class,
                () -> app.orderService().allOrders(customer, null));
    }

    @Test
    void stockCannotGoNegativeAndChangesAreLogged() {
        assertThrows(DomainException.class,
                () -> app.inventoryService().adjustStock(manager, book.id(), -10));
        app.inventoryService().adjustStock(manager, book.id(), 5);
        var history = app.inventoryService().stockHistory(manager, book.id());
        assertEquals(StockChangeReason.INITIAL_STOCK, history.get(0).reason());
        assertEquals(StockChangeReason.MANUAL_INCREASE, history.get(1).reason());
        assertEquals(8, book.stock().units());
    }

    @Test
    void deactivatedProductIsHiddenButPastOrdersStay() {
        Order order = placeOrder(1);
        app.productAdminService().deactivateProduct(manager, book.id());
        assertTrue(app.catalogService().listProducts(SortOption.NEWEST).isEmpty());
        assertThrows(NotFoundException.class,
                () -> app.cartService().addToCart(customer, book.id(), Quantity.ONE));
        assertEquals("Clean Code", app.orderService().myOrder(customer, order.id())
                .lines().get(0).productName());
    }

    @Test
    void searchFiltersOnlyActiveProducts() {
        var results = app.catalogService().search(new SearchQuery("clean"),
                ProductFilter.none().withCategory(books), SortOption.CHEAPEST);
        assertEquals(1, results.size());
        assertThrows(NotFoundException.class, () -> app.catalogService().search(null,
                ProductFilter.none().withCategory(new CategoryId("C-404")),
                SortOption.CHEAPEST));
    }

    @Test
    void managerFiltersOrdersByStatus() {
        Order order = placeOrder(1);
        assertEquals(1, app.orderService()
                .allOrders(manager, OrderStatus.AWAITING_PAYMENT).size());
        assertTrue(app.orderService().allOrders(manager, OrderStatus.PAID).isEmpty());
        assertThrows(DomainException.class, () -> app.orderService()
                .changeStatus(manager, order.id(), OrderStatus.PAID));
    }

    private Order placeOrder(int quantity) {
        app.profileService().addAddress(customer, new AddressDetails("Home", "Sara Karimi",
                new PhoneNumber("09121234567"), "Iran", "Tehran", "Azadi St.",
                new PostalCode("1234567890")), true);
        app.cartService().addToCart(customer, book.id(), new Quantity(quantity));
        app.checkoutService().startCheckout(customer);
        return app.checkoutService().placeOrder(customer);
    }

    /** Wraps the simulated gateway and remembers the last result it returned. */
    private static final class RecordingGateway implements PaymentGateway {

        private final SimulatedPaymentGateway delegate = new SimulatedPaymentGateway();
        private GatewayCallback lastCallback;

        @Override
        public GatewayCallback process(PaymentRequest request, GatewayAction action) {
            lastCallback = delegate.process(request, action);
            return lastCallback;
        }
    }
}
