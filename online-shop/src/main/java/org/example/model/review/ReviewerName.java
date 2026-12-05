package org.example.model.review;

import org.example.model.common.DomainException;

/**
 * The public name shown next to a review, for example "Kimia N.".
 *
 * <p>Only the first name and the initial of the last name are shown, so other customers
 * never see the reviewer's full name, e-mail or phone number.
 *
 * @param value the shortened public name
 */
public record ReviewerName(String value) {

    public ReviewerName {
        if (value == null || value.isBlank()) {
            throw new DomainException("Reviewer name is required.");
        }
    }

    /** Returns the public form of a full name: first word plus the last word's initial. */
    public static ReviewerName fromFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return new ReviewerName("Customer");
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return new ReviewerName(parts[0]);
        }
        String lastName = parts[parts.length - 1];
        return new ReviewerName(parts[0] + " " + lastName.charAt(0) + ".");
    }

    @Override
    public String toString() {
        return value;
    }
}
