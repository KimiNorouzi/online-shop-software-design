package org.example.cli;

import java.util.Locale;

import org.example.model.catalog.CategoryId;
import org.example.model.catalog.ProductId;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.order.OrderId;
import org.example.model.user.AddressId;

/**
 * Converts text typed in the terminal into domain values.
 *
 * <p>Every method throws DomainException or NumberFormatException for invalid text, which
 * {@link ConsoleIO#read} catches to ask again.
 */
public final class InputParsers {

    private InputParsers() {
    }

    /** Parses an amount such as "1500000" or "1,500,000". */
    public static Money money(String text) {
        return Money.of(Long.parseLong(text.replace(",", "").trim()));
    }

    public static Quantity quantity(String text) {
        return new Quantity(Integer.parseInt(text.trim()));
    }

    public static ProductId productId(String text) {
        return new ProductId(normalizeId(text));
    }

    public static CategoryId categoryId(String text) {
        return new CategoryId(normalizeId(text));
    }

    public static OrderId orderId(String text) {
        return new OrderId(normalizeId(text));
    }

    public static AddressId addressId(String text) {
        return new AddressId(normalizeId(text));
    }

    private static String normalizeId(String text) {
        return text.trim().toUpperCase(Locale.ROOT);
    }
}
