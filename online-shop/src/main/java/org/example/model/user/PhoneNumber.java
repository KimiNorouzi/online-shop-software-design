package org.example.model.user;

import java.util.regex.Pattern;

import org.example.model.common.DomainException;

/**
 * An Iranian mobile number in the form {@code 09XXXXXXXXX}.
 *
 * <p>Numbers written as {@code +989...} or {@code 00989...} are converted to the local form.
 *
 * @param value the normalised 11-digit number
 */
public record PhoneNumber(String value) {

    private static final Pattern MOBILE_PATTERN = Pattern.compile("^09\\d{9}$");

    /**
     * Creates a mobile number.
     *
     * <p>EFFECTS: Throws DomainException if value is null or is not a valid mobile number.
     */
    public PhoneNumber {
        String normalized = normalize(value);
        if (!MOBILE_PATTERN.matcher(normalized).matches()) {
            throw new DomainException("Mobile number must look like 09XXXXXXXXX.");
        }
        value = normalized;
    }

    private static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String digits = raw.replaceAll("[\\s-]", "");
        if (digits.startsWith("+98")) {
            return "0" + digits.substring(3);
        }
        if (digits.startsWith("0098")) {
            return "0" + digits.substring(4);
        }
        return digits;
    }

    @Override
    public String toString() {
        return value;
    }
}
