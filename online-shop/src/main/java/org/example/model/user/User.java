package org.example.model.user;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.example.model.common.DomainException;

/**
 * A registered account of the store: a customer or a manager.
 *
 * <p>The user owns its address book. Addresses are only reachable through the user, which
 * guarantees that a customer can only use or change his own addresses.
 *
 * <p>Abstraction function: a user is the person named {@code fullName}, reachable through
 * {@code email} and/or {@code phone}, acting with {@code role}, whose address book is the set
 * of values in {@code addresses} and whose default address is the entry with key
 * {@code defaultAddressId}.
 *
 * <p>Representation invariant:
 * <ul>
 *   <li>at least one of {@code email} and {@code phone} is non-null;</li>
 *   <li>{@code fullName} is not blank;</li>
 *   <li>every key of {@code addresses} equals the id of its value;</li>
 *   <li>{@code defaultAddressId} is null exactly when {@code addresses} is empty, and
 *       otherwise is a key of {@code addresses}.</li>
 * </ul>
 */
public class User {

    private static final int MAX_NAME_LENGTH = 100;

    private final UserId id;
    private final Role role;
    private final LocalDateTime registeredAt;
    private final Map<AddressId, Address> addresses = new LinkedHashMap<>();
    private String fullName;
    private Email email;
    private PhoneNumber phone;
    private PasswordHash passwordHash;
    private AddressId defaultAddressId;

    private User(UserId id, String fullName, Email email, PhoneNumber phone,
            PasswordHash passwordHash, Role role, LocalDateTime registeredAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.role = Objects.requireNonNull(role, "role");
        this.registeredAt = Objects.requireNonNull(registeredAt, "registeredAt");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        applyContactDetails(fullName, email, phone);
        checkRep();
    }

    /**
     * Creates a new account.
     *
     * <p>REQUIRES: id, passwordHash, role and registeredAt are non-null.
     * EFFECTS: Throws DomainException if fullName is blank or both email and phone are null;
     * otherwise returns a new user without addresses.
     */
    public static User register(UserId id, String fullName, Email email, PhoneNumber phone,
            PasswordHash passwordHash, Role role, LocalDateTime registeredAt) {
        return new User(id, fullName, email, phone, passwordHash, role, registeredAt);
    }

    public UserId id() {
        return id;
    }

    public String fullName() {
        return fullName;
    }

    public Optional<Email> email() {
        return Optional.ofNullable(email);
    }

    public Optional<PhoneNumber> phone() {
        return Optional.ofNullable(phone);
    }

    public Role role() {
        return role;
    }

    public boolean isManager() {
        return role == Role.MANAGER;
    }

    public LocalDateTime registeredAt() {
        return registeredAt;
    }

    /** Returns the stored password hash; it is only meant for credential checks. */
    public PasswordHash passwordHash() {
        return passwordHash;
    }

    /** Returns a view of the account that never contains the password. */
    public UserProfile profile() {
        return new UserProfile(id, fullName, email(), phone(), role, registeredAt,
                addresses.size());
    }

    /**
     * Changes the personal information of the account.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if newFullName is blank or too long, or if both
     * newEmail and newPhone are null, and in that case leaves this unchanged; otherwise
     * replaces the name, e-mail and phone.
     */
    public void updateProfile(String newFullName, Email newEmail, PhoneNumber newPhone) {
        applyContactDetails(newFullName, newEmail, newPhone);
        checkRep();
    }

    /**
     * Replaces the password hash.
     *
     * <p>REQUIRES: newHash is non-null.
     * MODIFIES: this.
     * EFFECTS: After the call, passwordHash() returns newHash.
     */
    public void changePassword(PasswordHash newHash) {
        this.passwordHash = Objects.requireNonNull(newHash, "newHash");
    }

    /** Returns the saved addresses in the order they were added. */
    public List<Address> addresses() {
        return List.copyOf(addresses.values());
    }

    public Optional<Address> defaultAddress() {
        return Optional.ofNullable(defaultAddressId).map(addresses::get);
    }

    public boolean isDefaultAddress(AddressId addressId) {
        return Objects.equals(defaultAddressId, addressId);
    }

    /**
     * Returns one of the user's own addresses.
     *
     * <p>EFFECTS: Throws DomainException if addressId is not in this user's address book,
     * which also covers an id that belongs to another user.
     */
    public Address address(AddressId addressId) {
        Address address = addresses.get(addressId);
        if (address == null) {
            throw new DomainException("Address " + addressId + " is not in your address book.");
        }
        return address;
    }

    /**
     * Adds an address to the address book.
     *
     * <p>REQUIRES: address is non-null.
     * MODIFIES: this.
     * EFFECTS: Throws DomainException if an address with the same id already exists.
     * Otherwise adds the address; it becomes the default if makeDefault is true or if it is
     * the first address of the user. Other addresses are unchanged.
     */
    public void addAddress(Address address, boolean makeDefault) {
        Objects.requireNonNull(address, "address");
        if (addresses.containsKey(address.id())) {
            throw new DomainException("Address " + address.id() + " already exists.");
        }
        addresses.put(address.id(), address);
        if (makeDefault || defaultAddressId == null) {
            defaultAddressId = address.id();
        }
        checkRep();
    }

    /**
     * Edits one address of the address book.
     *
     * <p>MODIFIES: the address with id addressId.
     * EFFECTS: Throws DomainException if the address does not belong to this user; otherwise
     * replaces its details. The default address does not change.
     */
    public void updateAddress(AddressId addressId, AddressDetails newDetails) {
        address(addressId).update(newDetails);
        checkRep();
    }

    /**
     * Removes an address from the address book.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the address does not belong to this user. Otherwise
     * removes it; if it was the default, the oldest remaining address becomes the default,
     * or there is no default when the book becomes empty.
     */
    public void removeAddress(AddressId addressId) {
        address(addressId);
        addresses.remove(addressId);
        if (addressId.equals(defaultAddressId)) {
            defaultAddressId = addresses.keySet().stream().findFirst().orElse(null);
        }
        checkRep();
    }

    /**
     * Marks one of the user's addresses as the default address.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Throws DomainException if the address does not belong to this user; otherwise
     * makes it the default.
     */
    public void markDefaultAddress(AddressId addressId) {
        address(addressId);
        defaultAddressId = addressId;
        checkRep();
    }

    private void applyContactDetails(String newFullName, Email newEmail, PhoneNumber newPhone) {
        if (newFullName == null || newFullName.isBlank()) {
            throw new DomainException("Full name is required.");
        }
        if (newFullName.trim().length() > MAX_NAME_LENGTH) {
            throw new DomainException("Full name is too long.");
        }
        if (newEmail == null && newPhone == null) {
            throw new DomainException("An e-mail address or a mobile number is required.");
        }
        this.fullName = newFullName.trim();
        this.email = newEmail;
        this.phone = newPhone;
    }

    private void checkRep() {
        assert fullName != null && !fullName.isBlank() : "blank full name";
        assert email != null || phone != null : "no contact information";
        for (Map.Entry<AddressId, Address> entry : addresses.entrySet()) {
            assert entry.getKey().equals(entry.getValue().id()) : "address key mismatch";
        }
        assert addresses.isEmpty() == (defaultAddressId == null) : "default address state";
        assert defaultAddressId == null || addresses.containsKey(defaultAddressId)
                : "unknown default address";
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof User user && id.equals(user.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "User[" + id + ", " + fullName + ", " + role + "]";
    }
}
