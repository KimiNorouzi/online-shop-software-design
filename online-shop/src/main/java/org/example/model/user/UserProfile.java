package org.example.model.user;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * A read-only view of an account that is safe to show to its owner.
 *
 * <p>The view deliberately has no password field, so the password hash cannot be displayed
 * through it.
 *
 * @param id           the account id
 * @param fullName     the owner's full name
 * @param email        the e-mail address, if the account has one
 * @param phone        the mobile number, if the account has one
 * @param role         the role of the account
 * @param registeredAt the moment the account was created
 * @param addressCount the number of saved addresses
 */
public record UserProfile(
        UserId id,
        String fullName,
        Optional<Email> email,
        Optional<PhoneNumber> phone,
        Role role,
        LocalDateTime registeredAt,
        int addressCount) {
}
