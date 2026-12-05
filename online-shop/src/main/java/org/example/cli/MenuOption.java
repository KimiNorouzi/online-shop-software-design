package org.example.cli;

import java.util.Objects;

/**
 * One entry of a menu: the text shown to the user and what happens when it is chosen.
 *
 * @param label  the text shown in the list of choices
 * @param action what to run when the entry is chosen
 */
public record MenuOption(String label, Runnable action) {

    public MenuOption {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("A menu option needs a label.");
        }
        Objects.requireNonNull(action, "action");
    }
}
