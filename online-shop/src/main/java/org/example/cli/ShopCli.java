package org.example.cli;

import java.util.Objects;

/**
 * The terminal user interface: shows the guest, customer or manager menu depending on who
 * is logged in, until the user exits.
 */
public class ShopCli {

    private final ConsoleIO io;
    private final CliSession session;
    private final GuestMenu guestMenu;
    private final CustomerMenu customerMenu;
    private final ManagerMenu managerMenu;

    public ShopCli(ConsoleIO io, CliSession session, GuestMenu guestMenu,
            CustomerMenu customerMenu, ManagerMenu managerMenu) {
        this.io = Objects.requireNonNull(io, "io");
        this.session = Objects.requireNonNull(session, "session");
        this.guestMenu = Objects.requireNonNull(guestMenu, "guestMenu");
        this.customerMenu = Objects.requireNonNull(customerMenu, "customerMenu");
        this.managerMenu = Objects.requireNonNull(managerMenu, "managerMenu");
    }

    /** Runs the program until the user chooses Exit or the input ends. */
    public void run() {
        try {
            boolean running = true;
            while (running) {
                if (!session.isLoggedIn()) {
                    running = guestMenu.run();
                } else if (session.isManager()) {
                    managerMenu.run();
                } else {
                    customerMenu.run();
                }
            }
        } catch (InputClosedException e) {
            io.blankLine();
        }
        io.println("Goodbye!");
    }
}
