package org.example.cli;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import org.example.model.user.Role;

/**
 * The terminal user interface: shows the guest menu, or the main menu of the logged-in
 * user's role, until the user exits.
 *
 * <p>The menu of each role is looked up in a map that CliAssembler fills, so supporting a new
 * role means registering one more menu instead of adding another branch here (Open/Closed
 * Principle).
 */
public class ShopCli {

    private final ConsoleIO io;
    private final CliSession session;
    private final GuestMenu guestMenu;
    private final Map<Role, MainMenu> menusByRole;

    public ShopCli(ConsoleIO io, CliSession session, GuestMenu guestMenu,
            Map<Role, MainMenu> menusByRole) {
        this.io = Objects.requireNonNull(io, "io");
        this.session = Objects.requireNonNull(session, "session");
        this.guestMenu = Objects.requireNonNull(guestMenu, "guestMenu");
        this.menusByRole = new EnumMap<>(Objects.requireNonNull(menusByRole, "menusByRole"));
        for (Role role : Role.values()) {
            if (!this.menusByRole.containsKey(role)) {
                throw new IllegalArgumentException("No main menu for role " + role + ".");
            }
        }
    }

    /** Runs the program until the user chooses Exit or the input ends. */
    public void run() {
        try {
            boolean running = true;
            while (running) {
                if (session.isLoggedIn()) {
                    menusByRole.get(session.role().orElseThrow()).run();
                } else {
                    running = guestMenu.run();
                }
            }
        } catch (InputClosedException e) {
            io.blankLine();
        }
        io.println("Goodbye!");
    }
}
