package org.example.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.example.model.cart.CartItem;
import org.example.model.cart.ShoppingCart;
import org.example.model.catalog.Product;
import org.example.model.catalog.ProductId;
import org.example.model.common.DomainException;
import org.example.model.order.Order;
import org.example.model.order.OrderDraft;
import org.example.model.order.OrderId;
import org.example.model.order.OrderLine;
import org.example.model.user.AddressId;
import org.example.model.user.SessionToken;
import org.example.model.user.User;
import org.example.model.user.UserId;
import org.example.service.exception.NotFoundException;
import org.example.service.storage.IdGenerator;
import org.example.service.storage.InMemoryRepository;
import org.example.service.storage.OrderRepository;

/**
 * Turns the cart of the logged-in customer into an order.
 *
 * <p>Covers user stories 20 (start checkout), 21 (choose shipping address) and 22 (see the
 * final amount). The flow is: start checkout, choose an address, review the total, place
 * the order. The placed order then waits for payment.
 */
public class CheckoutService {

    private final AuthService auth;
    private final InMemoryRepository<UserId, ShoppingCart> carts;
    private final InMemoryRepository<ProductId, Product> products;
    private final InMemoryRepository<UserId, OrderDraft> drafts;
    private final OrderRepository orders;
    private final IdGenerator ids;
    private final Clock clock;

    public CheckoutService(AuthService auth, InMemoryRepository<UserId, ShoppingCart> carts,
            InMemoryRepository<ProductId, Product> products,
            InMemoryRepository<UserId, OrderDraft> drafts, OrderRepository orders,
            IdGenerator ids, Clock clock) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.carts = Objects.requireNonNull(carts, "carts");
        this.products = Objects.requireNonNull(products, "products");
        this.drafts = Objects.requireNonNull(drafts, "drafts");
        this.orders = Objects.requireNonNull(orders, "orders");
        this.ids = Objects.requireNonNull(ids, "ids");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Starts checkout from the current cart.
     *
     * <p>MODIFIES: the draft store.
     * EFFECTS: Throws AuthenticationException without an active session, and
     * DomainException if the cart is empty or a product is no longer active or in stock.
     * Otherwise creates a draft whose lines carry the current catalogue prices (computed by
     * the system), pre-selects the default address if there is one, and returns it.
     */
    public OrderDraft startCheckout(SessionToken token) {
        User customer = auth.requireUser(token);
        ShoppingCart cart = carts.findById(customer.id())
                .filter(existing -> !existing.isEmpty())
                .orElseThrow(() -> new DomainException("Your cart is empty."));
        OrderDraft draft = new OrderDraft(customer.id(), priceLines(cart.items()));
        customer.defaultAddress()
                .ifPresent(address -> draft.chooseShippingAddress(address.details()));
        return drafts.save(draft);
    }

    /**
     * Chooses where the order is sent.
     *
     * <p>MODIFIES: the user's draft.
     * EFFECTS: Throws NotFoundException if checkout was not started, and DomainException if
     * the address is not in the customer's own address book. Otherwise stores a copy of the
     * address in the draft and returns the draft.
     */
    public OrderDraft chooseShippingAddress(SessionToken token, AddressId addressId) {
        User customer = auth.requireUser(token);
        OrderDraft draft = requireDraft(customer.id());
        draft.chooseShippingAddress(customer.address(addressId).details());
        return draft;
    }

    /** Returns the draft of the logged-in customer, including the final total. */
    public OrderDraft currentDraft(SessionToken token) {
        return requireDraft(auth.requireUser(token).id());
    }

    /**
     * Places the order.
     *
     * <p>MODIFIES: the order store, the user's cart and draft.
     * EFFECTS: Throws NotFoundException if checkout was not started, DomainException if no
     * shipping address was chosen or a product ran out of stock meanwhile. Otherwise stores
     * an order in state AWAITING_PAYMENT with the draft's lines, address and total, empties
     * the cart, discards the draft and returns the order.
     */
    public Order placeOrder(SessionToken token) {
        UserId customerId = auth.requireUser(token).id();
        OrderDraft draft = requireDraft(customerId);
        draft.lines().forEach(this::ensureAvailable);
        Order order = Order.place(new OrderId(ids.next("O")), draft, LocalDateTime.now(clock));
        orders.save(order);
        carts.findById(customerId).ifPresent(ShoppingCart::clear);
        drafts.deleteById(customerId);
        return order;
    }

    /** Discards the draft of the logged-in customer; the cart is not changed. */
    public void cancelCheckout(SessionToken token) {
        drafts.deleteById(auth.requireUser(token).id());
    }

    private List<OrderLine> priceLines(List<CartItem> items) {
        List<OrderLine> lines = new ArrayList<>();
        for (CartItem item : items) {
            Product product = products.findById(item.productId())
                    .orElseThrow(() -> new NotFoundException(
                            "Product " + item.productId() + " no longer exists."));
            if (!product.canSupply(item.quantity())) {
                throw new DomainException(product.name()
                        + " is not available in the requested quantity any more.");
            }
            lines.add(new OrderLine(product.id(), product.name(), product.price(),
                    item.quantity()));
        }
        return lines;
    }

    private void ensureAvailable(OrderLine line) {
        boolean available = products.findById(line.productId())
                .map(product -> product.canSupply(line.quantity()))
                .orElse(false);
        if (!available) {
            throw new DomainException(line.productName()
                    + " is not available in the requested quantity any more.");
        }
    }

    private OrderDraft requireDraft(UserId customerId) {
        return drafts.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Start checkout from your cart first."));
    }
}
