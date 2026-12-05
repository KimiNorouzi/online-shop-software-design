package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.model.common.Money;
import org.example.model.order.OrderId;
import org.example.model.payment.Payment;
import org.example.service.PaymentService;
import org.example.service.payment.GatewayAction;

/**
 * Walks the customer through paying an order on the simulated bank gateway page.
 *
 * <p>The amount shown comes from the order; the customer cannot type an amount.
 */
public class PaymentPrompt extends Menu {

    private final PaymentService payments;
    private final CliSession session;

    public PaymentPrompt(ConsoleIO io, PaymentService payments, CliSession session) {
        super(io);
        this.payments = Objects.requireNonNull(payments, "payments");
        this.session = Objects.requireNonNull(session, "session");
    }

    /**
     * Pays an order.
     *
     * <p>EFFECTS: Shows the amount, lets the customer act on the gateway page and prints the
     * verified result. A failed payment leaves the order waiting for payment.
     */
    public void pay(OrderId orderId, Money amount) {
        io.title("Payment gateway (simulation)");
        io.println("Order " + orderId + "  -  amount to pay: " + ConsoleFormatter.money(amount));
        int choice = io.choose("On the bank page you can",
                List.of("Confirm the payment", "Cancel the payment",
                        "Simulate: bank declines the card"), "Back to the store");
        if (choice == 0) {
            return;
        }
        GatewayAction action = GatewayAction.values()[choice - 1];
        attempt(() -> showResult(payments.payOrder(session.requireToken(), orderId, action)));
    }

    private void showResult(Payment payment) {
        if (payment.isSucceeded()) {
            io.success("Payment successful. Tracking code " + payment.maskedTrackingCode()
                    + ". Your order is now PAID.");
        } else {
            io.error("Payment failed: " + payment.failureReason().orElse("unknown reason"));
            io.println("Your order was NOT paid. You can try again from 'My orders'.");
        }
    }
}
