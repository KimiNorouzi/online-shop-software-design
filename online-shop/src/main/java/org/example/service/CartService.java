package org.example.service;

import java.util.List;
import java.util.Objects;

import org.example.model.cart.CartItem;
import org.example.model.cart.ShoppingCart;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;
import org.example.model.common.DomainException;
import org.example.model.common.Money;
import org.example.model.common.Quantity;
import org.example.model.user.SessionToken;
import org.example.model.user.UserId;
import org.example.service.dto.CartLineView;
import org.example.service.dto.CartView;
import org.example.service.exception.NotFoundException;
import org.example.service.storage.InMemoryRepository;

/**
 * Manages the shopping cart of the logged-in customer.
 *
 * <p>Covers user stories 15 to 19. Every operation works on the cart of the session's own
 * user, so a customer can never see or change another customer's cart.
 */
public class CartService {

    private final AuthService auth;
    private final InMemoryRepository<UserId, ShoppingCart> carts;
    private final InMemoryRepository<ProductId, Product> products;

    public CartService(AuthService auth, InMemoryRepository<UserId, ShoppingCart> carts,
            InMemoryRepository<ProductId, Product> products) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.carts = Objects.requireNonNull(carts, "carts");
        this.products = Objects.requireNonNull(products, "products");
    }

    /**
     * Adds units of a product to the cart.
     *
     * <p>MODIFIES: the user's cart.
     * EFFECTS: Throws NotFoundException if the product does not exist or is inactive, and
     * DomainException if it is out of stock or if the resulting quantity in the cart would
     * exceed the stock. Otherwise adds the units (increasing the quantity if the product is
     * already in the cart) and returns the updated cart.
     */
    public CartView addToCart(SessionToken token, ProductId productId, Quantity quantity) {
        ShoppingCart cart = cartOf(token);
        Product product = requireActiveProduct(productId);
        if (!product.isInStock()) {
            throw new DomainException(product.name() + " is out of stock.");
        }
        Quantity requested = new Quantity(cart.quantityOf(productId) + quantity.value());
        ensureStockCovers(product, requested);
        cart.addItem(productId, quantity);
        return toView(cart);
    }

    /**
     * Returns the cart of the logged-in customer with prices and total computed by the
     * system from the current catalogue.
     */
    public CartView viewCart(SessionToken token) {
        return toView(cartOf(token));
    }

    /**
     * Sets the quantity of a product that is in the cart.
     *
     * <p>MODIFIES: the user's cart.
     * EFFECTS: Throws DomainException if the product is not in the cart or newQuantity
     * exceeds the stock; otherwise sets the quantity and returns the updated cart. A quantity
     * below one cannot be expressed because {@link Quantity} is always positive.
     */
    public CartView changeQuantity(SessionToken token, ProductId productId,
            Quantity newQuantity) {
        ShoppingCart cart = cartOf(token);
        if (!cart.contains(productId)) {
            throw new DomainException("Product " + productId + " is not in the cart.");
        }
        ensureStockCovers(requireActiveProduct(productId), newQuantity);
        cart.changeQuantity(productId, newQuantity);
        return toView(cart);
    }

    /**
     * Removes a product from the cart.
     *
     * <p>EFFECTS: Throws DomainException if the product is not in the cart.
     */
    public CartView removeFromCart(SessionToken token, ProductId productId) {
        ShoppingCart cart = cartOf(token);
        cart.removeItem(productId);
        return toView(cart);
    }

    /**
     * Empties the cart.
     *
     * <p>EFFECTS: Afterwards the cart has no items and its total is zero.
     */
    public CartView clearCart(SessionToken token) {
        ShoppingCart cart = cartOf(token);
        cart.clear();
        return toView(cart);
    }

    private ShoppingCart cartOf(SessionToken token) {
        UserId userId = auth.requireUser(token).id();
        return carts.findById(userId).orElseGet(() -> carts.save(new ShoppingCart(userId)));
    }

    private Product requireActiveProduct(ProductId productId) {
        return products.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new NotFoundException(
                        "Product " + productId + " was not found or is not available."));
    }

    private static void ensureStockCovers(Product product, Quantity quantity) {
        if (!product.stock().covers(quantity)) {
            throw new DomainException("Only " + product.stock() + " unit(s) of "
                    + product.name() + " are available.");
        }
    }

    private CartView toView(ShoppingCart cart) {
        List<CartLineView> lines = cart.items().stream().map(this::toLineView).toList();
        return new CartView(lines, cart.total(this::currentPrice));
    }

    private CartLineView toLineView(CartItem item) {
        Product product = products.findById(item.productId()).orElseThrow();
        return new CartLineView(product.id(), product.name(), product.price(),
                item.quantity(), product.price().times(item.quantity()),
                product.canSupply(item.quantity()));
    }

    private Money currentPrice(ProductId productId) {
        return products.findById(productId).orElseThrow().price();
    }
}
