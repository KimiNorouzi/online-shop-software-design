package org.example.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import org.example.model.common.DomainException;

/**
 * All terminal input and output of the program.
 *
 * <p>The reading methods keep asking until the user types a valid value, so the menus never
 * have to deal with malformed text.
 */
public class ConsoleIO {

    private static final String RULE = "-".repeat(72);

    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleIO(InputStream in, PrintStream out) {
        this.in = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
    }

    public void title(String text) {
        out.println();
        out.println("=== " + text + " ===");
    }

    public void println(String text) {
        out.println(text);
    }

    public void blankLine() {
        out.println();
    }

    public void rule() {
        out.println(RULE);
    }

    public void success(String text) {
        out.println("[OK] " + text);
    }

    public void error(String text) {
        out.println("[!] " + text);
    }

    /**
     * Reads one line.
     *
     * <p>EFFECTS: Throws InputClosedException if the input has ended; otherwise returns the
     * trimmed line, which may be empty.
     */
    public String readLine(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new InputClosedException();
            }
            return line.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Reads a line and asks again while it is empty. */
    public String readRequired(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            error("This field cannot be empty.");
        }
    }

    /**
     * Reads a value and converts it with parser, asking again while conversion fails.
     *
     * <p>EFFECTS: Returns the first successfully parsed value. Parse errors raised as
     * DomainException, NumberFormatException or IllegalArgumentException are shown and the
     * question is repeated.
     */
    public <T> T read(String prompt, Function<String, T> parser) {
        while (true) {
            try {
                return parser.apply(readLine(prompt));
            } catch (DomainException | IllegalArgumentException e) {
                error(messageOf(e));
            }
        }
    }

    /** Like {@link #read}, but returns null when the user leaves the line empty. */
    public <T> T readOptional(String prompt, Function<String, T> parser) {
        while (true) {
            String line = readLine(prompt + " (leave empty to skip)");
            if (line.isEmpty()) {
                return null;
            }
            try {
                return parser.apply(line);
            } catch (DomainException | IllegalArgumentException e) {
                error(messageOf(e));
            }
        }
    }

    /** Reads a whole number between min and max (both included). */
    public int readInt(String prompt, int min, int max) {
        return read(prompt, text -> {
            int value = Integer.parseInt(text);
            if (value < min || value > max) {
                throw new IllegalArgumentException(
                        "Enter a number between " + min + " and " + max + ".");
            }
            return value;
        });
    }

    /** Asks a yes/no question. */
    public boolean confirm(String question) {
        while (true) {
            String answer = readLine(question + " (y/n)").toLowerCase(Locale.ROOT);
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            error("Please answer y or n.");
        }
    }

    /**
     * Shows a numbered menu and returns the chosen option.
     *
     * <p>EFFECTS: Returns a value from 1 to options.size() for an option, or 0 for the
     * {@code zeroLabel} entry (usually "Back" or "Exit").
     */
    public int choose(String heading, List<String> options, String zeroLabel) {
        title(heading);
        for (int i = 0; i < options.size(); i++) {
            out.println("  " + (i + 1) + ") " + options.get(i));
        }
        out.println("  0) " + zeroLabel);
        return readInt("Choose", 0, options.size());
    }

    private static String messageOf(RuntimeException e) {
        if (e instanceof NumberFormatException) {
            return "Please enter a valid number.";
        }
        return e.getMessage();
    }
}
