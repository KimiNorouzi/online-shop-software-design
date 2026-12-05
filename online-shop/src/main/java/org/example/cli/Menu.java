package org.example.cli;

import java.util.Objects;

import org.example.model.common.DomainException;
import org.example.service.exception.ServiceException;

/**
 * The common base of all menus: access to the console and a safe way to run an action.
 */
public abstract class Menu {

    protected final ConsoleIO io;

    protected Menu(ConsoleIO io) {
        this.io = Objects.requireNonNull(io, "io");
    }

    /**
     * Runs an action and shows any business error to the user instead of stopping the
     * program.
     *
     * <p>EFFECTS: Returns true if the action finished normally, false if it was stopped by
     * a DomainException or ServiceException (whose message is printed).
     */
    protected boolean attempt(Runnable action) {
        try {
            action.run();
            return true;
        } catch (DomainException | ServiceException e) {
            io.error(e.getMessage());
            return false;
        }
    }
}
