package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.model.order.Order;
import org.example.model.order.OrderDraft;
import org.example.model.user.Address;
import org.example.service.CheckoutService;
import org.example.service.ProfileService;

/**
 * The checkout flow: review lines, choose a shipping address, see the final amount, place
 * the order and pay.
 */
public class CheckoutMenu extends Menu {

    private final CheckoutService checkout;
    private final ProfileService profiles;
    private final ProfileMenu profileMenu;
    private final PaymentPrompt paymentPrompt;
    private final CliSession session;

    public CheckoutMenu(ConsoleIO io, CheckoutService checkout, ProfileService profiles,
            ProfileMenu profileMenu, PaymentPrompt paymentPrompt, CliSession session) {
        super(io);
        this.checkout = Objects.requireNonNull(checkout, "checkout");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.profileMenu = Objects.requireNonNull(profileMenu, "profileMenu");
        this.paymentPrompt = Objects.requireNonNull(paymentPrompt, "paymentPrompt");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Runs the whole checkout; any business error stops it with a message. */
    public void run() {
        attempt(this::checkoutSteps);
    }

    private void checkoutSteps() {
        OrderDraft draft = checkout.startCheckout(session.requireToken());
        io.title("Checkout");
        draft.lines().forEach(line -> io.println(ConsoleFormatter.orderLine(line)));
        chooseAddress();
        draft = checkout.currentDraft(session.requireToken());
        io.rule();
        io.println("Ship to:      " + draft.shippingAddress().orElseThrow().toSingleLine());
        io.println("FINAL AMOUNT: " + ConsoleFormatter.money(draft.total())
                + "  (calculated by the store)");
        if (!io.confirm("Place this order?")) {
            checkout.cancelCheckout(session.requireToken());
            io.println("Checkout cancelled. Your cart was not changed.");
            return;
        }
        Order order = checkout.placeOrder(session.requireToken());
        io.success("Order " + order.id() + " was placed and is waiting for payment.");
        paymentPrompt.pay(order.id(), order.total());
    }

    private void chooseAddress() {
        List<Address> addresses = profiles.listAddresses(session.requireToken());
        if (addresses.isEmpty()) {
            io.println("You have no saved address yet. Please add one.");
            Address added = profileMenu.addAddress();
            checkout.chooseShippingAddress(session.requireToken(), added.id());
            return;
        }
        List<String> labels = addresses.stream()
                .map(address -> ConsoleFormatter.address(address,
                        profiles.isDefaultAddress(session.requireToken(), address.id())))
                .toList();
        int choice = io.choose("Choose the shipping address", labels,
                "Add a new address");
        Address selected = choice == 0 ? profileMenu.addAddress() : addresses.get(choice - 1);
        checkout.chooseShippingAddress(session.requireToken(), selected.id());
    }
}
