package org.example.service.dto;

import java.util.List;

import org.example.model.common.Money;

/**
 * The content of a cart and its total, both computed by the system.
 *
 * @param lines the cart lines in the order they were added
 * @param total the sum of all line totals
 */
public record CartView(List<CartLineView> lines, Money total) {

    public CartView {
        lines = List.copyOf(lines);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /** Returns the total number of units over all lines. */
    public int unitCount() {
        return lines.stream().mapToInt(line -> line.quantity().value()).sum();
    }
}
