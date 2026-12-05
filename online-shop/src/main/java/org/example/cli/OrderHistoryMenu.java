package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.model.order.Order;
import org.example.model.order.OrderId;
import org.example.model.payment.Payment;
import org.example.service.OrderService;
import org.example.service.PaymentService;

/** The customer's order history, order details and retrying unpaid orders. */
public class OrderHistoryMenu extends Menu {

    private final OrderService orders;
    private final PaymentService payments;
    private final PaymentPrompt paymentPrompt;
    private final CliSession session;

    public OrderHistoryMenu(ConsoleIO io, OrderService orders, PaymentService payments,
            PaymentPrompt paymentPrompt, CliSession session) {
        super(io);
        this.orders = Objects.requireNonNull(orders, "orders");
        this.payments = Objects.requireNonNull(payments, "payments");
        this.paymentPrompt = Objects.requireNonNull(paymentPrompt, "paymentPrompt");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Lists the orders and lets the customer open one. */
    public void run() {
        attempt(this::listAndOpen);
    }

    private void listAndOpen() {
        List<Order> myOrders = orders.myOrders(session.requireToken());
        io.title("My orders");
        if (myOrders.isEmpty()) {
            io.println("You have not placed any orders yet.");
            return;
        }
        myOrders.forEach(order -> io.println(ConsoleFormatter.orderRow(order)));
        OrderId orderId = io.readOptional("Order id to open", InputParsers::orderId);
        if (orderId != null) {
            showOrder(orderId);
        }
    }

    private void showOrder(OrderId orderId) {
        Order order = orders.myOrder(session.requireToken(), orderId);
        io.title("Order " + order.id());
        io.println("Placed:  " + ConsoleFormatter.dateTime(order.placedAt()));
        io.println("Status:  " + order.status());
        io.println("Ship to: " + order.shippingAddress().toSingleLine());
        io.rule();
        order.lines().forEach(line -> io.println(ConsoleFormatter.orderLine(line)));
        io.rule();
        io.println("Total:   " + ConsoleFormatter.money(order.total()));
        List<Payment> attempts = payments.paymentsOf(session.requireToken(), orderId);
        io.println("Payment attempts:");
        if (attempts.isEmpty()) {
            io.println("  none");
        }
        attempts.forEach(payment -> io.println("  " + ConsoleFormatter.paymentRow(payment)));
        if (order.isPayable() && io.confirm("This order is not paid yet. Pay now?")) {
            paymentPrompt.pay(order.id(), order.total());
        }
    }
}
