package org.example.service.repository;

import java.util.List;

import org.example.model.catalog.ProductId;
import org.example.model.order.Order;
import org.example.model.order.OrderId;
import org.example.model.order.OrderStatus;
import org.example.model.user.UserId;

/** Stores orders and answers the queries that the order use cases need. */
public interface OrderRepository extends Repository<OrderId, Order> {

    /** Returns the orders of one customer, newest first. */
    List<Order> findByCustomer(UserId customerId);

    /** Returns all orders, newest first. */
    List<Order> findAllNewestFirst();

    /** Returns the orders that are in {@code status}, newest first. */
    List<Order> findByStatus(OrderStatus status);

    /** Returns true if the customer has a paid order that contains the product. */
    boolean hasPaidOrderContaining(UserId customerId, ProductId productId);
}
