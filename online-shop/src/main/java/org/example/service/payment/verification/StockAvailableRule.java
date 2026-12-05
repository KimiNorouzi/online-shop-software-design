package org.example.service.payment.verification;

import java.util.Objects;
import java.util.Optional;

import org.example.model.order.Order;
import org.example.model.order.OrderLine;
import org.example.model.payment.Payment;
import org.example.service.payment.GatewayCallback;
import org.example.service.repository.ProductRepository;

/** Rejects the payment if the warehouse can no longer supply every ordered line. */
public class StockAvailableRule implements PaymentVerificationRule {

    private final ProductRepository products;

    public StockAvailableRule(ProductRepository products) {
        this.products = Objects.requireNonNull(products, "products");
    }

    @Override
    public Optional<String> check(GatewayCallback callback, Payment payment, Order order) {
        return order.lines().stream()
                .filter(line -> !isCovered(line))
                .findFirst()
                .map(line -> line.productName() + " is out of stock.");
    }

    private boolean isCovered(OrderLine line) {
        return products.findById(line.productId())
                .map(product -> product.canSupply(line.quantity()))
                .orElse(false);
    }
}
