package org.example.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.example.model.order.Order;
import org.example.model.order.OrderId;
import org.example.model.order.OrderStatus;
import org.example.model.payment.Payment;
import org.example.model.user.SessionToken;
import org.example.model.user.User;
import org.example.service.dto.ManagedOrderView;
import org.example.service.exception.NotFoundException;
import org.example.service.repository.OrderRepository;
import org.example.service.repository.PaymentRepository;
import org.example.service.repository.UserRepository;

/**
 * Shows orders to their customers and lets managers follow and advance all orders.
 *
 * <p>Covers user stories 26 and 27 (customer side) and 36 (management side).
 */
public class OrderService {

    private final AccessGuard auth;
    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final UserRepository users;
    private final Clock clock;

    public OrderService(AccessGuard auth, OrderRepository orders, PaymentRepository payments,
            UserRepository users, Clock clock) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.orders = Objects.requireNonNull(orders, "orders");
        this.payments = Objects.requireNonNull(payments, "payments");
        this.users = Objects.requireNonNull(users, "users");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Returns the orders of the logged-in customer, newest first, each with its status. */
    public List<Order> myOrders(SessionToken token) {
        return orders.findByCustomer(auth.requireUser(token).id());
    }

    /**
     * Returns one order of the logged-in customer.
     *
     * <p>EFFECTS: Throws NotFoundException if the order does not exist or belongs to another
     * customer (both cases look the same, so other customers' order ids are not revealed).
     */
    public Order myOrder(SessionToken token, OrderId orderId) {
        User customer = auth.requireUser(token);
        return orders.findById(orderId)
                .filter(order -> order.belongsTo(customer.id()))
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
    }

    /**
     * Returns all orders of the store for a manager, optionally only those in one status.
     *
     * <p>EFFECTS: Throws AccessDeniedException if the user is not a manager. If status is
     * null all orders are returned, newest first.
     */
    public List<ManagedOrderView> allOrders(SessionToken managerToken, OrderStatus status) {
        auth.requireManager(managerToken);
        List<Order> selected = status == null
                ? orders.findAllNewestFirst()
                : orders.findByStatus(status);
        return selected.stream().map(this::toManagedView).toList();
    }

    /**
     * Returns one order for a manager.
     *
     * <p>EFFECTS: Throws AccessDeniedException for non-managers and NotFoundException if the
     * order does not exist.
     */
    public ManagedOrderView managedOrder(SessionToken managerToken, OrderId orderId) {
        auth.requireManager(managerToken);
        return toManagedView(requireOrder(orderId));
    }

    /**
     * Moves an order to its next state, for example from PAID to PROCESSING.
     *
     * <p>MODIFIES: the order.
     * EFFECTS: Throws AccessDeniedException for non-managers, NotFoundException if the order
     * does not exist, and DomainException if the move is not allowed (including any attempt
     * to set PAID by hand). Otherwise changes the status and returns the updated view.
     */
    public ManagedOrderView changeStatus(SessionToken managerToken, OrderId orderId,
            OrderStatus next) {
        auth.requireManager(managerToken);
        Order order = requireOrder(orderId);
        order.moveTo(next, LocalDateTime.now(clock));
        return toManagedView(order);
    }

    private Order requireOrder(OrderId orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
    }

    private ManagedOrderView toManagedView(Order order) {
        String customerName = users.findById(order.customerId())
                .map(User::fullName)
                .orElse("(deleted account)");
        List<Payment> attempts = payments.findByOrder(order.id());
        String trackingCode = attempts.stream()
                .filter(Payment::isSucceeded)
                .findFirst()
                .map(Payment::maskedTrackingCode)
                .orElse("-");
        return new ManagedOrderView(order, customerName,
                payments.findLatestByOrder(order.id()).map(Payment::status), trackingCode,
                attempts.size());
    }
}
