package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.example.model.catalog.ProductId;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.order.Order;
import org.example.model.order.OrderDraft;
import org.example.model.order.OrderId;
import org.example.model.order.OrderLine;
import org.example.model.order.OrderStatus;
import org.example.model.payment.Payment;
import org.example.model.payment.PaymentId;
import org.example.model.user.AddressDetails;
import org.example.model.user.PhoneNumber;
import org.example.model.user.PostalCode;
import org.example.model.user.UserId;
import org.junit.jupiter.api.Test;

class OrderAndPaymentTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 1, 10, 0);

    @Test
    void draftWithoutAddressCannotBePlaced() {
        OrderDraft draft = sampleDraft();
        assertThrows(DomainException.class, () -> Order.place(new OrderId("O-1"), draft, NOW));
    }

    @Test
    void placedOrderHasTheDraftTotalAndAwaitsPayment() {
        Order order = placedOrder();
        assertEquals(Money.of(250), order.total());
        assertEquals(OrderStatus.AWAITING_PAYMENT, order.status());
        assertTrue(order.isPayable());
    }

    @Test
    void onlyAVerifiedPaymentCanMarkAnOrderPaid() {
        Order order = placedOrder();
        assertThrows(DomainException.class, () -> order.moveTo(OrderStatus.PAID, NOW));
        order.markPaid(NOW);
        assertThrows(DomainException.class, () -> order.markPaid(NOW));
    }

    @Test
    void statusMovesOnlyForward() {
        Order order = placedOrder();
        assertThrows(DomainException.class, () -> order.moveTo(OrderStatus.SHIPPED, NOW));
        order.markPaid(NOW);
        order.moveTo(OrderStatus.PROCESSING, NOW);
        order.moveTo(OrderStatus.SHIPPED, NOW);
        assertThrows(DomainException.class, () -> order.moveTo(OrderStatus.CANCELLED, NOW));
    }

    @Test
    void paymentIsCompletedExactlyOnce() {
        Payment payment = Payment.start(new PaymentId("PAY-1"), new OrderId("O-1"),
                Money.of(250), NOW);
        payment.markSucceeded("123456789012", NOW);
        assertThrows(DomainException.class, () -> payment.markSucceeded("999", NOW));
        assertThrows(DomainException.class, () -> payment.markFailed("late", NOW));
        assertEquals("********9012", payment.maskedTrackingCode());
    }

    private static OrderDraft sampleDraft() {
        OrderLine line = new OrderLine(new ProductId("P-1"), "Book", Money.of(125),
                new Quantity(2));
        return new OrderDraft(new UserId("U-1"), List.of(line));
    }

    private static Order placedOrder() {
        OrderDraft draft = sampleDraft();
        draft.chooseShippingAddress(new AddressDetails("Home", "Ali Ahmadi",
                new PhoneNumber("09121234567"), "Iran", "Tehran", "Azadi St.",
                new PostalCode("1234567890")));
        return Order.place(new OrderId("O-1"), draft, NOW);
    }
}
