package org.example.model.user;

import java.util.Objects;

/**
 * An entry of a customer's address book.
 *
 * <p>An address has its own identity so the customer can edit or delete one specific entry.
 * Its content is an immutable {@link AddressDetails} value that is replaced on edit.
 */
public class Address {

    private final AddressId id;
    private AddressDetails details;

    public Address(AddressId id, AddressDetails details) {
        this.id = Objects.requireNonNull(id, "id");
        this.details = Objects.requireNonNull(details, "details");
    }

    public AddressId id() {
        return id;
    }

    public AddressDetails details() {
        return details;
    }

    /**
     * Replaces the content of this address.
     *
     * <p>REQUIRES: newDetails is non-null.
     * MODIFIES: this.
     * EFFECTS: After the call, details() returns newDetails; the id is unchanged.
     */
    void update(AddressDetails newDetails) {
        this.details = Objects.requireNonNull(newDetails, "newDetails");
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Address address && id.equals(address.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
