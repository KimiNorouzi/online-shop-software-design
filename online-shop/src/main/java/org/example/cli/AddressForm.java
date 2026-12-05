package org.example.cli;

import java.util.Objects;

import org.example.model.common.DomainException;
import org.example.model.user.AddressDetails;
import org.example.model.user.PhoneNumber;
import org.example.model.user.PostalCode;

/** Asks the user for the fields of a postal address. Used by the profile and checkout. */
public class AddressForm {

    private final ConsoleIO io;

    public AddressForm(ConsoleIO io) {
        this.io = Objects.requireNonNull(io, "io");
    }

    /**
     * Reads a complete, valid address.
     *
     * <p>EFFECTS: Repeats each question until its answer is valid, then returns the address.
     */
    public AddressDetails read() {
        while (true) {
            String title = io.readRequired("Address title (e.g. Home)");
            String recipient = io.readRequired("Recipient name");
            PhoneNumber phone = io.read("Recipient mobile (09XXXXXXXXX)", PhoneNumber::new);
            String country = io.readRequired("Country");
            String city = io.readRequired("City");
            String street = io.readRequired("Street, building, unit");
            PostalCode postalCode = io.read("Postal code (10 digits)", PostalCode::new);
            try {
                return new AddressDetails(title, recipient, phone, country, city, street,
                        postalCode);
            } catch (DomainException e) {
                io.error(e.getMessage());
            }
        }
    }
}
