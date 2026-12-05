package org.example.model.user;

import java.util.Locale;
import java.util.regex.Pattern;

import org.example.model.common.DomainException;

/**
 * A syntactically valid e-mail address, stored in lower case.
 *
 * @param value the normalised address
 */
public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Creates an e-mail address.
     *
     * <p>EFFECTS: Throws DomainException if value is null or not a valid address; otherwise
     * stores the trimmed, lower-case form.
     */
    public Email {
        if (value == null || !EMAIL_PATTERN.matcher(value.trim()).matches()) {
            throw new DomainException("E-mail address has an invalid format.");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
    }

    /** Returns true if {@code text} has the shape of an e-mail address. */
    public static boolean looksLikeEmail(String text) {
        return text != null && text.contains("@");
    }

    @Override
    public String toString() {
        return value;
    }
}
