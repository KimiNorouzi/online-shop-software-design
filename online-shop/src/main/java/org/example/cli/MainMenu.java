package org.example.cli;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import org.example.service.Authenticator;

/**
 * The main menu of a logged-in user, built from a list of {@link MenuOption}s.
 *
 * <p>The customer menu and the management panel used to be two classes with the same loop,
 * a hard-coded list of labels and a {@code switch} over the choice. Adding an entry meant
 * editing both the list and the switch. Now each menu is configured with its options when
 * the CLI is assembled, so new entries are added without modifying this class
 * (Open/Closed Principle), and the shared log-out logic exists once.
 */
public class MainMenu extends Menu {

    private final Authenticator auth;
    private final CliSession session;
    private final Supplier<String> heading;
    private final List<MenuOption> options;

    public MainMenu(ConsoleIO io, Authenticator auth, CliSession session,
            Supplier<String> heading, List<MenuOption> options) {
        super(io);
        this.auth = Objects.requireNonNull(auth, "auth");
        this.session = Objects.requireNonNull(session, "session");
        this.heading = Objects.requireNonNull(heading, "heading");
        this.options = List.copyOf(Objects.requireNonNull(options, "options"));
        if (this.options.isEmpty()) {
            throw new IllegalArgumentException("A main menu needs at least one option.");
        }
    }

    /** Shows the menu until the user logs out. */
    public void run() {
        List<String> labels = options.stream().map(MenuOption::label).toList();
        while (session.isLoggedIn()) {
            int choice = io.choose(heading.get(), labels, "Log out");
            if (choice == 0) {
                logOut();
            } else {
                options.get(choice - 1).action().run();
            }
        }
    }

    private void logOut() {
        attempt(() -> auth.logout(session.requireToken()));
        session.clear();
        io.success("You have logged out.");
    }
}
