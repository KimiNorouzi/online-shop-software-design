package org.example.cli;

import java.util.List;
import java.util.Objects;

import org.example.service.Authenticator;

/** The main menu of the management panel. */
public class ManagerMenu extends Menu {

    private final Authenticator auth;
    private final ManagerProductMenu productMenu;
    private final ManagerInventoryMenu inventoryMenu;
    private final ManagerOrderMenu orderMenu;
    private final CliSession session;

    public ManagerMenu(ConsoleIO io, Authenticator auth, ManagerProductMenu productMenu,
            ManagerInventoryMenu inventoryMenu, ManagerOrderMenu orderMenu,
            CliSession session) {
        super(io);
        this.auth = Objects.requireNonNull(auth, "auth");
        this.productMenu = Objects.requireNonNull(productMenu, "productMenu");
        this.inventoryMenu = Objects.requireNonNull(inventoryMenu, "inventoryMenu");
        this.orderMenu = Objects.requireNonNull(orderMenu, "orderMenu");
        this.session = Objects.requireNonNull(session, "session");
    }

    /** Shows the management panel until the manager logs out. */
    public void run() {
        while (session.isLoggedIn()) {
            int choice = io.choose("Management panel - " + session.displayName(),
                    List.of("Products and categories", "Inventory", "Orders"), "Log out");
            switch (choice) {
                case 1 -> productMenu.run();
                case 2 -> inventoryMenu.run();
                case 3 -> orderMenu.run();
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
