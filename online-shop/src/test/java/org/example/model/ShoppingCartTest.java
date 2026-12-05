package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.example.model.cart.ShoppingCart;
import org.example.model.catalog.ProductId;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShoppingCartTest {

    private static final ProductId BOOK = new ProductId("P-1");
    private static final ProductId PEN = new ProductId("P-2");
    private static final Map<ProductId, Money> PRICES =
            Map.of(BOOK, Money.of(100), PEN, Money.of(15));

    private ShoppingCart cart;

    @BeforeEach
    void createCart() {
        cart = new ShoppingCart(new UserId("U-1"));
    }

    @Test
    void addingTheSameProductTwiceIncreasesItsQuantity() {
        cart.addItem(BOOK, new Quantity(2));
        cart.addItem(BOOK, new Quantity(3));
        assertEquals(5, cart.quantityOf(BOOK));
        assertEquals(1, cart.lineCount());
    }

    @Test
    void totalIsComputedFromCatalogPrices() {
        cart.addItem(BOOK, new Quantity(2));
        cart.addItem(PEN, new Quantity(4));
        assertEquals(Money.of(260), cart.total(PRICES::get));
    }

    @Test
    void removingOrChangingAMissingProductFails() {
        assertThrows(DomainException.class, () -> cart.removeItem(BOOK));
        assertThrows(DomainException.class, () -> cart.changeQuantity(BOOK, Quantity.ONE));
    }

    @Test
    void clearingEmptiesTheCartAndResetsTheTotal() {
        cart.addItem(BOOK, Quantity.ONE);
        cart.addItem(PEN, Quantity.ONE);
        cart.clear();
        assertTrue(cart.isEmpty());
        assertEquals(Money.ZERO, cart.total(PRICES::get));
    }

    @Test
    void returnedItemsDoNotExposeTheRepresentation() {
        cart.addItem(BOOK, Quantity.ONE);
        var snapshot = cart.items();
        cart.addItem(PEN, Quantity.ONE);
        assertEquals(1, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
    }
}
