package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.model.catalog.ProductId;
import org.example.model.common.Quantity;
import org.example.service.CartService;
import org.example.service.dto.CartView;

/** The shopping cart page of a logged-in customer. */
public class CartMenu extends Menu {

    private final CartService carts;
    private final CheckoutMenu checkoutMenu;
    private final CliSession session;

    public CartMenu(ConsoleIO io, CartService carts, CheckoutMenu checkoutMenu,
            CliSession session) {
        super(io);
        this.carts = Objects.requireNonNull(carts, "carts");
        this.checkoutMenu = Objects.requireNonNull(checkoutMenu, "checkoutMenu");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Shows the cart and its actions until the user goes back. */
    public void run() {
        while (true) {
            if (!attempt(this::printCart)) {
                return;
            }
            int choice = io.choose("Cart actions", List.of("Change a quantity",
                    "Remove a product", "Empty the cart", "Checkout"), "Back");
            switch (choice) {
                case 1 -> attempt(this::changeQuantity);
                case 2 -> attempt(this::removeProduct);
                case 3 -> attempt(this::emptyCart);
                case 4 -> checkoutMenu.run();
                default -> {
                    return;
                }
            }
        }
    }

    private void printCart() {
        CartView cart = carts.viewCart(session.requireToken());
        io.title("My cart");
        if (cart.isEmpty()) {
            io.println("Your cart is empty.");
            return;
        }
        cart.lines().forEach(line -> io.println(ConsoleFormatter.cartLine(line)));
        io.rule();
        io.println("Total (calculated by the store): " + ConsoleFormatter.money(cart.total()));
    }

    private void changeQuantity() {
        ProductId productId = io.read("Product id", InputParsers::productId);
        Quantity quantity = io.read("New quantity (at least 1)", InputParsers::quantity);
        carts.changeQuantity(session.requireToken(), productId, quantity);
        io.success("Quantity updated.");
    }

    private void removeProduct() {
        ProductId productId = io.read("Product id to remove", InputParsers::productId);
        carts.removeFromCart(session.requireToken(), productId);
        io.success("Product removed from the cart.");
    }

    private void emptyCart() {
        if (io.confirm("Remove every product from the cart?")) {
            carts.clearCart(session.requireToken());
            io.success("Your cart is now empty.");
        }
    }
}
