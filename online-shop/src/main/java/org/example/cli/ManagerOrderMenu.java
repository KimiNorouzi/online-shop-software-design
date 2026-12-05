package org.example.cli;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.example.model.order.Order;
import org.example.model.order.OrderId;
import org.example.model.order.OrderStatus;
import org.example.service.OrderService;
import org.example.service.dto.ManagedOrderView;

/** The order section of the management panel. */
public class ManagerOrderMenu extends Menu {

    private final OrderService orders;
    private final CliSession session;

    public ManagerOrderMenu(ConsoleIO io, OrderService orders, CliSession session) {
        super(io);
        this.orders = Objects.requireNonNull(orders, "orders");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Shows the order management menu until the manager goes back. */
    public void run() {
        while (true) {
            int choice = io.choose("Orders", List.of("All orders", "Filter by status",
                    "Open an order", "Change the status of an order"), "Back");
            switch (choice) {
                case 1 -> attempt(() -> listOrders(null));
                case 2 -> attempt(() -> listOrders(chooseStatus("Show orders with status")));
                case 3 -> attempt(this::openOrder);
                case 4 -> attempt(this::changeStatus);
                default -> {
                    return;
                }
            }
        }
    }

    private void listOrders(OrderStatus status) {
        List<ManagedOrderView> views = orders.allOrders(session.requireToken(), status);
        io.title(status == null ? "All orders" : "Orders with status " + status);
        if (views.isEmpty()) {
            io.println("No orders found.");
        }
        views.forEach(view -> io.println(ConsoleFormatter.managedOrderRow(view)));
    }

    private void openOrder() {
        OrderId orderId = io.read("Order id", InputParsers::orderId);
        ManagedOrderView view = orders.managedOrder(session.requireToken(), orderId);
        Order order = view.order();
        io.title("Order " + order.id());
        io.println("Customer:  " + view.customerName());
        io.println("Placed:    " + ConsoleFormatter.dateTime(order.placedAt()));
        io.println("Status:    " + order.status());
        io.println("Ship to:   " + order.shippingAddress().toSingleLine());
        order.lines().forEach(line -> io.println("  " + ConsoleFormatter.orderLine(line)));
        io.println("Total:     " + ConsoleFormatter.money(order.total()));
        io.println("Payment:   " + view.latestPayment().map(Enum::name).orElse("none")
                + ", attempts " + view.paymentAttempts()
                + ", tracking " + view.maskedTrackingCode());
    }

    private void changeStatus() {
        OrderId orderId = io.read("Order id", InputParsers::orderId);
        ManagedOrderView view = orders.managedOrder(session.requireToken(), orderId);
        OrderStatus current = view.order().status();
        List<OrderStatus> allowed = current.nextStates().stream()
                .filter(status -> status != OrderStatus.PAID)
                .sorted()
                .toList();
        if (allowed.isEmpty()) {
            io.println("Order " + orderId + " is " + current + "; its status cannot change.");
            return;
        }
        List<String> labels = allowed.stream().map(Enum::name).toList();
        int choice = io.choose("Current status " + current + ". New status", labels, "Cancel");
        if (choice == 0) {
            return;
        }
        orders.changeStatus(session.requireToken(), orderId, allowed.get(choice - 1));
        io.success("Order " + orderId + " is now " + allowed.get(choice - 1) + ".");
    }

    private OrderStatus chooseStatus(String heading) {
        List<OrderStatus> statuses = Arrays.asList(OrderStatus.values());
        List<String> labels = statuses.stream().map(Enum::name).toList();
        int choice = io.choose(heading, labels, "Any status");
        return choice == 0 ? null : statuses.get(choice - 1);
    }
}
