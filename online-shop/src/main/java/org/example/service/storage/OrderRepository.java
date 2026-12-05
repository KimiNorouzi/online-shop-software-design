package org.example.service.storage;

import java.util.Comparator;
import java.util.List;

import org.example.model.catalog.ProductId;
import org.example.model.order.Order;
import org.example.model.order.OrderId;
import org.example.model.order.OrderStatus;
import org.example.model.user.UserId;

/** Stores orders and answers the queries that the order use cases need. */
public class OrderRepository extends InMemoryRepository<OrderId, Order> {

    private static final Comparator<Order> NEWEST_FIRST =
            Comparator.comparing(Order::placedAt).reversed();

    public OrderRepository() {
        super(Order::id);
    }

    /** Returns the orders of one customer, newest first. */
    public List<Order> findByCustomer(UserId customerId) {
        return findAll(order -> order.belongsTo(customerId)).stream()
                .sorted(NEWEST_FIRST)
                .toList();
    }

    /** Returns all orders, newest first. */
    public List<Order> findAllNewestFirst() {
        return findAll().stream().sorted(NEWEST_FIRST).toList();
    }

    /** Returns the orders that are in {@code status}, newest first. */
    public List<Order> findByStatus(OrderStatus status) {
        return findAll(order -> order.status() == status).stream()
                .sorted(NEWEST_FIRST)
                .toList();
    }

    /** Returns true if the customer has a paid order that contains the product. */
    public boolean hasPaidOrderContaining(UserId customerId, ProductId productId) {
        return exists(order -> order.belongsTo(customerId)
                && order.status().isPaid()
                && order.contains(productId));
    }
}
