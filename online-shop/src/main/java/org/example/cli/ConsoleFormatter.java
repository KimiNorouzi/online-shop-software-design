package org.example.cli;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.example.model.catalog.Product;
import org.example.model.catalog.StockChange;
import org.example.model.common.Money;
import org.example.model.order.Order;
import org.example.model.order.OrderLine;
import org.example.model.payment.Payment;
import org.example.model.user.Address;
import org.example.service.dto.CartLineView;
import org.example.service.dto.ManagedOrderView;
import org.example.service.dto.ReviewView;

/** Turns model objects into the short text rows printed by the menus. */
public final class ConsoleFormatter {

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ROOT);
    private static final int NAME_WIDTH = 28;

    private ConsoleFormatter() {
    }

    public static String money(Money money) {
        return money.toString();
    }

    public static String dateTime(LocalDateTime time) {
        return time.format(DATE_TIME);
    }

    /** Returns the average rating as text, for example "4.5/5 (2)" or "no ratings". */
    public static String rating(Product product) {
        if (product.ratings().count() == 0) {
            return "no ratings";
        }
        return String.format(Locale.ROOT, "%.1f/5 (%d)", product.averageRating(),
                product.ratings().count());
    }

    /** Returns one row of a product list as seen by customers. */
    public static String productRow(Product product) {
        String availability = product.isInStock() ? "in stock" : "out of stock";
        return String.format(Locale.ROOT, "%-7s %-28s %-15s %18s  %-12s %s",
                product.id(), shorten(product.name()), shorten(product.details().brand()),
                money(product.price()), availability, rating(product));
    }

    /** Returns one row of a product list as seen by managers (with stock and state). */
    public static String managedProductRow(Product product) {
        return String.format(Locale.ROOT, "%-7s %-28s %18s  stock %-5d %-9s sold %d",
                product.id(), shorten(product.name()), money(product.price()),
                product.stock().units(), product.isActive() ? "active" : "INACTIVE",
                product.unitsSold());
    }

    public static String cartLine(CartLineView line) {
        String warning = line.available() ? "" : "  <- not available any more";
        return String.format(Locale.ROOT, "%-7s %-28s %15s x %-3d = %18s%s",
                line.productId(), shorten(line.productName()), money(line.unitPrice()),
                line.quantity().value(), money(line.lineTotal()), warning);
    }

    public static String orderLine(OrderLine line) {
        return String.format(Locale.ROOT, "%-7s %-28s %15s x %-3d = %18s",
                line.productId(), shorten(line.productName()), money(line.unitPrice()),
                line.quantity().value(), money(line.lineTotal()));
    }

    public static String orderRow(Order order) {
        return String.format(Locale.ROOT, "%-7s %s  %-17s %3d item(s)  %18s",
                order.id(), dateTime(order.placedAt()), order.status(), order.unitCount(),
                money(order.total()));
    }

    public static String managedOrderRow(ManagedOrderView view) {
        Order order = view.order();
        String payment = view.latestPayment().map(Enum::name).orElse("no payment");
        return String.format(Locale.ROOT, "%-7s %s  %-20s %-17s %18s  payment: %s",
                order.id(), dateTime(order.placedAt()), shorten(view.customerName()),
                order.status(), money(order.total()), payment);
    }

    public static String paymentRow(Payment payment) {
        String detail = payment.isSucceeded()
                ? "tracking " + payment.maskedTrackingCode()
                : payment.failureReason().orElse("");
        return String.format(Locale.ROOT, "%-9s %s  %-9s %s", payment.id(),
                dateTime(payment.startedAt()), payment.status(), detail);
    }

    public static String address(Address address, boolean isDefault) {
        return address.id() + "  " + address.details().toSingleLine()
                + (isDefault ? "  [default]" : "");
    }

    public static String review(ReviewView review) {
        String stars = review.rating().map(Object::toString).orElse("not rated");
        return review.authorName() + " (" + stars + ", " + dateTime(review.writtenAt())
                + "): " + review.comment();
    }

    public static String stockChange(StockChange change) {
        String who = change.changedByUser().map(Object::toString).orElse("system");
        return String.format(Locale.ROOT, "%s  %-16s %5d -> %-5d (%+d) by %s",
                dateTime(change.changedAt()), change.reason(), change.previousStock().units(),
                change.newStock().units(), change.delta(), who);
    }

    private static String shorten(String text) {
        return text.length() <= NAME_WIDTH ? text : text.substring(0, NAME_WIDTH - 3) + "...";
    }
}
