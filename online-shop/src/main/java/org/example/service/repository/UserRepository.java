package org.example.service.repository;

import java.util.Optional;

import org.example.model.user.Email;
import org.example.model.user.PhoneNumber;
import org.example.model.user.User;
import org.example.model.user.UserId;

/** Stores user accounts and finds them by their login identifiers. */
public interface UserRepository extends Repository<UserId, User> {

    Optional<User> findByEmail(Email email);

    Optional<User> findByPhone(PhoneNumber phone);

    /**
     * Finds an account by the text a user types at login: an e-mail or a mobile number.
     *
     * <p>EFFECTS: Returns empty if the text is neither a valid e-mail nor a valid mobile
     * number, or if no account uses it.
     */
    Optional<User> findByLoginIdentifier(String identifier);
}
