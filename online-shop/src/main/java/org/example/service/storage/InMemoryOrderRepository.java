package org.example.service.storage;

import java.util.Comparator;
import java.util.List;

import org.example.model.catalog.ProductId;
import org.example.model.order.Order;
import org.example.model.order.OrderId;
import org.example.model.order.OrderStatus;
import org.example.model.user.UserId;
import org.example.service.repository.OrderRepository;

/** Stores orders and answers the queries that the order use cases need. */
public class InMemoryOrderRepository extends AbstractInMemoryRepository<OrderId, Order>
        implements OrderRepository {

    private static final Comparator<Order> NEWEST_FIRST =
            Comparator.comparing(Order::placedAt).reversed();

    public InMemoryOrderRepository() {
        super(Order::id);
    }

    /** Returns the orders of one customer, newest first. */
    @Override
    public List<Order> findByCustomer(UserId customerId) {
        return store.findAll(order -> order.belongsTo(customerId)).stream()
                .sorted(NEWEST_FIRST)
                .toList();
    }

    /** Returns all orders, newest first. */
    @Override
    public List<Order> findAllNewestFirst() {
        return store.findAll().stream().sorted(NEWEST_FIRST).toList();
    }

    /** Returns the orders that are in {@code status}, newest first. */
    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return store.findAll(order -> order.status() == status).stream()
                .sorted(NEWEST_FIRST)
                .toList();
    }

    /** Returns true if the customer has a paid order that contains the product. */
    @Override
    public boolean hasPaidOrderContaining(UserId customerId, ProductId productId) {
        return store.exists(order -> order.belongsTo(customerId)
                && order.status().isPaid()
                && order.contains(productId));
    }
}
