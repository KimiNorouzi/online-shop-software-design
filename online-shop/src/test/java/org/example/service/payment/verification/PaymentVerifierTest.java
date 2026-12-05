package org.example.service.payment.verification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.example.model.catalog.ProductId;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.order.Order;
import org.example.model.order.OrderDraft;
import org.example.model.order.OrderId;
import org.example.model.order.OrderLine;
import org.example.model.payment.Payment;
import org.example.model.payment.PaymentId;
import org.example.model.user.AddressDetails;
import org.example.model.user.PhoneNumber;
import org.example.model.user.PostalCode;
import org.example.model.user.UserId;
import org.example.service.payment.GatewayCallback;
import org.junit.jupiter.api.Test;

/** Checks that the verifier applies its rules in order and can be extended with new ones. */
class PaymentVerifierTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 1, 10, 0);

    private final Order order = order();
    private final Payment payment =
            Payment.start(new PaymentId("PAY-1"), order.id(), order.total(), NOW);

    @Test
    void acceptsWhenNoRuleRejects() {
        PaymentVerifier verifier = new PaymentVerifier(List.of(new GatewayApprovalRule(),
                new AmountMatchesRule(), new OrderPayableRule()));

        assertTrue(verifier.findRejection(approved(order.total()), payment, order).isEmpty());
    }

    @Test
    void reportsTheFirstRejection() {
        PaymentVerifier verifier = new PaymentVerifier(List.of(new GatewayApprovalRule(),
                new AmountMatchesRule()));

        assertEquals(Optional.of("The paid amount does not match the order total."),
                verifier.findRejection(approved(Money.of(1)), payment, order));
    }

    @Test
    void newRulesCanBeAddedWithoutChangingTheVerifier() {
        PaymentVerificationRule limit = (callback, attempt, checked) ->
                checked.total().isGreaterThan(Money.of(100))
                        ? Optional.of("Over the limit.")
                        : Optional.empty();
        PaymentVerifier verifier = new PaymentVerifier(List.of(new GatewayApprovalRule(), limit));

        assertEquals(Optional.of("Over the limit."),
                verifier.findRejection(approved(order.total()), payment, order));
    }

    private GatewayCallback approved(Money amount) {
        return new GatewayCallback(payment.id(), true, amount, "123456789012", "ok");
    }

    private static Order order() {
        OrderDraft draft = new OrderDraft(new UserId("U-1"), List.of(new OrderLine(
                new ProductId("P-1"), "Pen", Money.of(500), new Quantity(2))));
        draft.chooseShippingAddress(address());
        return Order.place(new OrderId("O-1"), draft, NOW);
    }

    private static AddressDetails address() {
        return new AddressDetails("Home", "Sara Karimi", new PhoneNumber("09121234567"),
                "Iran", "Tehran", "Azadi St.", new PostalCode("1234567890"));
    }
}
