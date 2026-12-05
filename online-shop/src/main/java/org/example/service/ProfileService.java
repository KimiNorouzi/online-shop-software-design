package org.example.service;

import java.util.List;
import java.util.Objects;

import org.example.model.user.Address;
import org.example.model.user.AddressDetails;
import org.example.model.user.AddressId;
import org.example.model.user.Email;
import org.example.model.user.PhoneNumber;
import org.example.model.user.SessionToken;
import org.example.model.user.User;
import org.example.model.user.UserProfile;
import org.example.service.exception.ConflictException;
import org.example.service.repository.IdGenerator;
import org.example.service.repository.UserRepository;

/**
 * Lets a logged-in customer view and edit the profile and manage the address book.
 *
 * <p>Covers user stories 5 (view profile), 6 (edit profile) and 7 (manage addresses).
 */
public class ProfileService {

    private final AuthService auth;
    private final UserRepository users;
    private final IdGenerator ids;

    public ProfileService(AuthService auth, UserRepository users, IdGenerator ids) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.users = Objects.requireNonNull(users, "users");
        this.ids = Objects.requireNonNull(ids, "ids");
    }

    /**
     * Returns the profile of the logged-in user.
     *
     * <p>EFFECTS: Throws AuthenticationException without an active session. The returned
     * profile never contains the password.
     */
    public UserProfile viewProfile(SessionToken token) {
        return auth.requireUser(token).profile();
    }

    /**
     * Updates the personal information of the logged-in user.
     *
     * <p>MODIFIES: the user.
     * EFFECTS: Throws DomainException if the name is empty, both contacts are empty, or a
     * contact has an invalid format; throws ConflictException if the new e-mail or mobile
     * belongs to another account. Otherwise stores the new values and returns the profile.
     */
    public UserProfile updateProfile(SessionToken token, String fullName, String email,
            String phone) {
        User user = auth.requireUser(token);
        Email newEmail = isBlank(email) ? null : new Email(email);
        PhoneNumber newPhone = isBlank(phone) ? null : new PhoneNumber(phone);
        ensureNotUsedByOthers(user, newEmail, newPhone);
        user.updateProfile(fullName, newEmail, newPhone);
        return user.profile();
    }

    /** Returns the addresses of the logged-in user. */
    public List<Address> listAddresses(SessionToken token) {
        return auth.requireUser(token).addresses();
    }

    /** Returns true if addressId is the default address of the logged-in user. */
    public boolean isDefaultAddress(SessionToken token, AddressId addressId) {
        return auth.requireUser(token).isDefaultAddress(addressId);
    }

    /**
     * Adds an address to the address book of the logged-in user.
     *
     * <p>MODIFIES: the user's address book.
     * EFFECTS: Returns the new address. It becomes the default if makeDefault is true or if
     * it is the user's first address.
     */
    public Address addAddress(SessionToken token, AddressDetails details, boolean makeDefault) {
        User user = auth.requireUser(token);
        Address address = new Address(new AddressId(ids.next("A")), details);
        user.addAddress(address, makeDefault);
        return address;
    }

    /**
     * Edits one of the logged-in user's addresses.
     *
     * <p>EFFECTS: Throws DomainException if the address is not in the user's address book.
     */
    public void updateAddress(SessionToken token, AddressId addressId, AddressDetails details) {
        auth.requireUser(token).updateAddress(addressId, details);
    }

    /**
     * Deletes one of the logged-in user's addresses. Existing orders keep their own copy.
     *
     * <p>EFFECTS: Throws DomainException if the address is not in the user's address book.
     */
    public void removeAddress(SessionToken token, AddressId addressId) {
        auth.requireUser(token).removeAddress(addressId);
    }

    /** Makes one of the logged-in user's addresses the default. */
    public void setDefaultAddress(SessionToken token, AddressId addressId) {
        auth.requireUser(token).markDefaultAddress(addressId);
    }

    private void ensureNotUsedByOthers(User user, Email email, PhoneNumber phone) {
        if (email != null && users.findByEmail(email).filter(other -> !other.equals(user))
                .isPresent()) {
            throw new ConflictException("This e-mail address belongs to another account.");
        }
        if (phone != null && users.findByPhone(phone).filter(other -> !other.equals(user))
                .isPresent()) {
            throw new ConflictException("This mobile number belongs to another account.");
        }
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
