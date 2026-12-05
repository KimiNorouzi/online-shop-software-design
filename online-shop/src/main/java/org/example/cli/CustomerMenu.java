package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.service.Authenticator;

/** The main menu of a logged-in customer. */
public class CustomerMenu extends Menu {

    private final Authenticator auth;
    private final CatalogMenu catalogMenu;
    private final CartMenu cartMenu;
    private final OrderHistoryMenu orderHistoryMenu;
    private final ProfileMenu profileMenu;
    private final CliSession session;

    public CustomerMenu(ConsoleIO io, Authenticator auth, CatalogMenu catalogMenu,
            CartMenu cartMenu, OrderHistoryMenu orderHistoryMenu, ProfileMenu profileMenu,
            CliSession session) {
        super(io);
        this.auth = Objects.requireNonNull(auth, "auth");
        this.catalogMenu = Objects.requireNonNull(catalogMenu, "catalogMenu");
        this.cartMenu = Objects.requireNonNull(cartMenu, "cartMenu");
        this.orderHistoryMenu = Objects.requireNonNull(orderHistoryMenu, "orderHistoryMenu");
        this.profileMenu = Objects.requireNonNull(profileMenu, "profileMenu");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Shows the customer menu until the customer logs out. */
    public void run() {
        while (session.isLoggedIn()) {
            int choice = io.choose("Hello, " + session.displayName(), List.of("Store",
                    "My cart", "My orders", "My profile and addresses"), "Log out");
            switch (choice) {
                case 1 -> catalogMenu.run();
                case 2 -> cartMenu.run();
                case 3 -> orderHistoryMenu.run();
                case 4 -> profileMenu.run();
                default -> logOut();
            }
        }
    }

    private void logOut() {
        attempt(() -> auth.logout(session.requireToken()));
        session.clear();
        io.success("You have logged out.");
    }
}
