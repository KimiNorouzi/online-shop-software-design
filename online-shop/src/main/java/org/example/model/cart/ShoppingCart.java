package org.example.model.cart;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.example.model.catalog.ProductId;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.user.UserId;

/**
 * The shopping cart of one customer.
 *
 * <p>Abstract value: a finite mapping from products to positive quantities. A product that is
 * not in the cart has quantity zero.
 *
 * <p>Abstraction function: AF(c) = { (p, q) | c.items contains key p with value q }.
 *
 * <p>Representation invariant: {@code owner} is non-null; {@code items} contains no null key
 * and no null value. (Positivity of every quantity is guaranteed by {@link Quantity}.)
 *
 * <p>The cart never stores prices. Its total is computed from a {@link UnitPriceProvider},
 * so the amount is always calculated by the system.
 */
public class ShoppingCart {

    private final UserId owner;
    private final Map<ProductId, Quantity> items = new LinkedHashMap<>();

    /** Creates an empty cart for {@code owner}. */
    public ShoppingCart(UserId owner) {
        this.owner = Objects.requireNonNull(owner, "owner");
        checkRep();
    }

    public UserId owner() {
        return owner;
    }

    public boolean isOwnedBy(UserId userId) {
        return owner.equals(userId);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean contains(ProductId productId) {
        return items.containsKey(productId);
    }

    /** Returns the number of different products in the cart. */
    public int lineCount() {
        return items.size();
    }

    /** Returns the quantity of a product in the cart, or 0 if it is absent. */
    public int quantityOf(ProductId productId) {
        Quantity quantity = items.get(productId);
        return quantity == null ? 0 : quantity.value();
    }

    /**
     * Returns the lines of the cart in the order products were first added.
     *
     * <p>EFFECTS: The returned list is unmodifiable and does not change when the cart
     * changes later.
     */
    public List<CartItem> items() {
        List<CartItem> lines = new ArrayList<>();
        items.forEach((productId, quantity) -> lines.add(new CartItem(productId, quantity)));
        return List.copyOf(lines);
    }

    /**
     * Adds units of a product.
     *
     * <p>REQUIRES: productId and quantity are non-null.
     * MODIFIES: this.
     * EFFECTS: After the call quantityOf(productId) equals its previous value plus quantity;
     * if the product was already in the cart only its quantity grows. Returns the new
     * quantity. Other lines are unchanged.
     */
    public Quantity addItem(ProductId productId, Quantity quantity) {
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(quantity, "quantity");
        Quantity newQuantity = items.containsKey(productId)
                ? items.get(productId).plus(quantity)
                : quantity;
        items.put(productId, newQuantity);
        checkRep();
        return newQuantity;
    }

    /**
     * Sets the quantity of a product that is already in the cart.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the product is not in the cart; otherwise
     * quantityOf(productId) equals newQuantity after the call.
     */
    public void changeQuantity(ProductId productId, Quantity newQuantity) {
        requireLine(productId);
        items.put(productId, Objects.requireNonNull(newQuantity, "newQuantity"));
        checkRep();
    }

    /**
     * Removes a product from the cart.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the product is not in the cart; otherwise
     * quantityOf(productId) is 0 after the call and other lines are unchanged.
     */
    public void removeItem(ProductId productId) {
        requireLine(productId);
        items.remove(productId);
        checkRep();
    }

    /**
     * Empties the cart.
     *
     * <p>MODIFIES: this.
     * EFFECTS: After the call isEmpty() is true and the total is zero.
     */
    public void clear() {
        items.clear();
        checkRep();
    }

    /**
     * Computes the total price of the cart.
     *
     * <p>REQUIRES: prices supplies a price for every product in the cart.
     * EFFECTS: Returns the sum of unit price times quantity over all lines, or zero for an
     * empty cart. Does not modify the cart.
     */
    public Money total(UnitPriceProvider prices) {
        Money total = Money.ZERO;
        for (Map.Entry<ProductId, Quantity> line : items.entrySet()) {
            total = total.plus(prices.unitPriceOf(line.getKey()).times(line.getValue()));
        }
        return total;
    }

    private void requireLine(ProductId productId) {
        if (!items.containsKey(productId)) {
            throw new DomainException("Product " + productId + " is not in the cart.");
        }
    }

    private void checkRep() {
        assert owner != null : "cart without owner";
        for (Map.Entry<ProductId, Quantity> entry : items.entrySet()) {
            assert entry.getKey() != null && entry.getValue() != null : "null cart entry";
        }
    }
}
