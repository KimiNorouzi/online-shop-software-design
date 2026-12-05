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
import org.example.model.order.Order;
import org.example.model.order.OrderId;
import org.example.model.order.OrderLine;
import org.example.model.payment.Payment;
import org.example.model.payment.PaymentId;
import org.example.model.user.SessionToken;
import org.example.model.user.User;
import org.example.service.exception.ConflictException;
import org.example.service.exception.NotFoundException;
import org.example.service.payment.GatewayAction;
import org.example.service.payment.GatewayCallback;
import org.example.service.payment.PaymentGateway;
import org.example.service.payment.PaymentRequest;
import org.example.service.storage.IdGenerator;
import org.example.service.storage.InMemoryRepository;
import org.example.service.storage.OrderRepository;
import org.example.service.storage.PaymentRepository;
import org.example.service.storage.StockChangeLog;

/**
 * Pays orders through the payment gateway and verifies what the gateway reports.
 *
 * <p>Covers user stories 23 (pay), 24 (failed payment) and 25 (payment verification). An
 * order becomes PAID only after the gateway's report has been checked against the store's
 * own records: the attempt must still be pending, the amount must equal the order total and
 * the order must still be payable.
 */
public class PaymentService {

    private static final String SUPERSEDED = "Replaced by a newer payment attempt.";

    private final AuthService auth;
    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final InMemoryRepository<ProductId, Product> products;
    private final StockChangeLog stockLog;
    private final PaymentGateway gateway;
    private final IdGenerator ids;
    private final Clock clock;

    public PaymentService(AuthService auth, OrderRepository orders, PaymentRepository payments,
            InMemoryRepository<ProductId, Product> products, StockChangeLog stockLog,
            PaymentGateway gateway, IdGenerator ids, Clock clock) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.orders = Objects.requireNonNull(orders, "orders");
        this.payments = Objects.requireNonNull(payments, "payments");
        this.products = Objects.requireNonNull(products, "products");
        this.stockLog = Objects.requireNonNull(stockLog, "stockLog");
        this.gateway = Objects.requireNonNull(gateway, "gateway");
        this.ids = Objects.requireNonNull(ids, "ids");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Pays one of the customer's orders: starts an attempt, sends it to the gateway and
     * verifies the gateway's answer.
     *
     * <p>MODIFIES: payments, and on success the order and product stock.
     * EFFECTS: Throws as startPayment does. Otherwise returns the completed attempt: if it
     * SUCCEEDED the order is PAID; if it FAILED the order stays AWAITING_PAYMENT and can be
     * paid again.
     */
    public Payment payOrder(SessionToken token, OrderId orderId, GatewayAction customerAction) {
        PaymentRequest request = startPayment(token, orderId);
        GatewayCallback callback = gateway.process(request, customerAction);
        return completePayment(callback);
    }

    /**
     * Starts a payment attempt for the full order total.
     *
     * <p>MODIFIES: payments.
     * EFFECTS: Throws NotFoundException if the order does not exist or belongs to another
     * customer, and DomainException if the order is not awaiting payment (for example it is
     * already paid). Otherwise marks any earlier pending attempt as failed, stores a new
     * PENDING attempt whose amount is the order total, and returns the gateway request. The
     * customer has no way to choose the amount.
     */
    public PaymentRequest startPayment(SessionToken token, OrderId orderId) {
        User customer = auth.requireUser(token);
        Order order = orders.findById(orderId)
                .filter(found -> found.belongsTo(customer.id()))
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        if (!order.isPayable()) {
            throw new DomainException(
                    "Order " + orderId + " cannot be paid; its status is " + order.status() + ".");
        }
        abandonPendingAttempts(orderId);
        Payment payment = Payment.start(new PaymentId(ids.next("PAY")), orderId, order.total(),
                now());
        payments.save(payment);
        return new PaymentRequest(payment.id(), orderId, payment.amount());
    }

    /**
     * Receives and verifies the gateway's report about a payment attempt.
     *
     * <p>MODIFIES: the payment, and on success the order and product stock.
     * EFFECTS: Throws NotFoundException if the attempt is unknown, ConflictException if it
     * has already succeeded (a successful payment is never registered twice) and
     * DomainException if it already failed. Otherwise:
     * <ul>
     *   <li>if the gateway reports failure, the attempt becomes FAILED and the order is
     *       unchanged;</li>
     *   <li>if the paid amount differs from the order total, the order is no longer
     *       payable, or the stock no longer covers the order, the attempt becomes FAILED;</li>
     *   <li>otherwise the stock of every ordered product is reduced (and logged), the
     *       attempt becomes SUCCEEDED and the order becomes PAID.</li>
     * </ul>
     * Returns the completed attempt.
     */
    public Payment completePayment(GatewayCallback callback) {
        Payment payment = payments.findById(callback.paymentId())
                .orElseThrow(() -> new NotFoundException("Unknown payment attempt."));
        if (payment.isSucceeded()) {
            throw new ConflictException("This payment has already been registered.");
        }
        if (!payment.isPending()) {
            throw new DomainException("This payment attempt has already been closed.");
        }
        Order order = orders.findById(payment.orderId()).orElseThrow(
                () -> new NotFoundException("Order " + payment.orderId() + " was not found."));
        String rejection = findRejectionReason(callback, payment, order);
        if (rejection != null) {
            payment.markFailed(rejection, now());
            return payment;
        }
        order.lines().forEach(this::sellLine);
        payment.markSucceeded(callback.trackingCode(), now());
        order.markPaid(now());
        return payment;
    }

    /** Returns every payment attempt of one of the customer's own orders, oldest first. */
    public List<Payment> paymentsOf(SessionToken token, OrderId orderId) {
        User customer = auth.requireUser(token);
        orders.findById(orderId)
                .filter(order -> order.belongsTo(customer.id()))
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        return payments.findByOrder(orderId);
    }

    private String findRejectionReason(GatewayCallback callback, Payment payment, Order order) {
        if (!callback.successful()) {
            return callback.message();
        }
        if (!callback.paidAmount().equals(payment.amount())
                || !payment.amount().equals(order.total())) {
            return "The paid amount does not match the order total.";
        }
        if (!order.isPayable()) {
            return "The order is no longer waiting for payment.";
        }
        for (OrderLine line : order.lines()) {
            boolean covered = products.findById(line.productId())
                    .map(product -> product.canSupply(line.quantity()))
                    .orElse(false);
            if (!covered) {
                return line.productName() + " is out of stock.";
            }
        }
        return null;
    }

    private void sellLine(OrderLine line) {
        Product product = products.findById(line.productId()).orElseThrow();
        Stock before = product.stock();
        product.recordSale(line.quantity());
        stockLog.record(new StockChange(product.id(), before, product.stock(),
                StockChangeReason.ORDER_PAYMENT, null, now()));
    }

    private void abandonPendingAttempts(OrderId orderId) {
        payments.findByOrder(orderId).stream()
                .filter(Payment::isPending)
                .forEach(pending -> pending.markFailed(SUPERSEDED, now()));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
