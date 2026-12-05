package org.example.service.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.example.model.catalog.CategoryId;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductDetails;
import org.example.model.catalog.ProductId;
import org.example.model.catalog.Stock;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.order.OrderDraft;
import org.example.model.order.OrderLine;
import org.example.model.user.UserId;
import org.example.service.repository.OrderDraftRepository;
import org.example.service.repository.ProductRepository;
import org.junit.jupiter.api.Test;

/** Checks the in-memory repositories through their interfaces only. */
class InMemoryRepositoryTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 1, 10, 0);

    @Test
    void productRepositoryListsOnlyActiveProducts() {
        ProductRepository products = new InMemoryProductRepository();
        Product shown = product("P-1");
        Product hidden = product("P-2");
        hidden.deactivate();
        products.save(shown);
        products.save(hidden);

        assertEquals(List.of(shown), products.findActive());
        assertEquals(2, products.findAll().size());
    }

    @Test
    void draftRepositoryCanDeleteDrafts() {
        OrderDraftRepository drafts = new InMemoryOrderDraftRepository();
        UserId customer = new UserId("U-1");
        drafts.save(new OrderDraft(customer, List.of(new OrderLine(new ProductId("P-1"),
                "Pen", Money.of(100), Quantity.ONE))));

        assertTrue(drafts.existsById(customer));
        assertTrue(drafts.deleteById(customer));
        assertFalse(drafts.existsById(customer));
        assertFalse(drafts.deleteById(customer));
    }

    @Test
    void savingTheSameIdReplacesTheRecord() {
        ProductRepository products = new InMemoryProductRepository();
        products.save(product("P-1"));
        products.save(product("P-1"));

        assertEquals(1, products.findAll().size());
    }

    private static Product product(String id) {
        return Product.create(new ProductId(id), new ProductDetails("Pen", "", "Bic", List.of()),
                Money.of(100), new Stock(5), new CategoryId("C-1"), NOW);
    }
}
