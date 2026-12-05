package org.example.model.user;

import org.example.model.common.DomainException;

/**
 * The content of a postal address: who receives the parcel and where.
 *
 * <p>This is an immutable value. An order copies it at checkout time, so later edits or
 * removals in the customer's address book never change the address of an existing order.
 *
 * @param title         a short label chosen by the customer, such as "Home"
 * @param recipientName the full name of the person who receives the parcel
 * @param phone         the recipient's mobile number
 * @param country       the country name
 * @param city          the city name
 * @param street        the street, building and unit
 * @param postalCode    the ten-digit postal code
 */
public record AddressDetails(
        String title,
        String recipientName,
        PhoneNumber phone,
        String country,
        String city,
        String street,
        PostalCode postalCode) {

    private static final int MAX_TEXT_LENGTH = 200;

    /**
     * Creates address details.
     *
     * <p>EFFECTS: Throws DomainException if any text field is blank or too long, or if phone
     * or postalCode is null; otherwise stores trimmed values.
     */
    public AddressDetails {
        title = requireText(title, "Address title");
        recipientName = requireText(recipientName, "Recipient name");
        country = requireText(country, "Country");
        city = requireText(city, "City");
        street = requireText(street, "Street address");
        if (phone == null) {
            throw new DomainException("Recipient phone number is required.");
        }
        if (postalCode == null) {
            throw new DomainException("Postal code is required.");
        }
    }

    private static String requireText(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new DomainException(fieldName + " is required.");
        }
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new DomainException(fieldName + " is too long.");
        }
        return text.trim();
    }

    /** Returns the address as one readable line. */
    public String toSingleLine() {
        return String.format("%s: %s, %s, %s (postal code %s), recipient %s, %s",
                title, street, city, country, postalCode, recipientName, phone);
    }
}
