package org.example.model.user;

import java.util.regex.Pattern;

import org.example.model.common.DomainException;

/**
 * A ten-digit Iranian postal code.
 *
 * @param value the postal code digits
 */
public record PostalCode(String value) {

    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^\\d{10}$");

    public PostalCode {
        if (value == null || !POSTAL_CODE_PATTERN.matcher(value.trim()).matches()) {
            throw new DomainException("Postal code must contain exactly 10 digits.");
        }
        value = value.trim();
    }

    @Override
    public String toString() {
        return value;
    }
}
