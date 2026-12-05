package org.example.service.storage;

import java.util.Optional;

import org.example.model.common.DomainException;
import org.example.model.user.Email;
import org.example.model.user.PhoneNumber;
import org.example.model.user.User;
import org.example.model.user.UserId;

/** Stores user accounts and finds them by their login identifiers. */
public class UserRepository extends InMemoryRepository<UserId, User> {

    public UserRepository() {
        super(User::id);
    }

    public Optional<User> findByEmail(Email email) {
        return findFirst(user -> user.email().filter(email::equals).isPresent());
    }

    public Optional<User> findByPhone(PhoneNumber phone) {
        return findFirst(user -> user.phone().filter(phone::equals).isPresent());
    }

    /**
     * Finds an account by the text a user types at login: an e-mail or a mobile number.
     *
     * <p>EFFECTS: Returns empty if the text is neither a valid e-mail nor a valid mobile
     * number, or if no account uses it.
     */
    public Optional<User> findByLoginIdentifier(String identifier) {
        try {
            return Email.looksLikeEmail(identifier)
                    ? findByEmail(new Email(identifier))
                    : findByPhone(new PhoneNumber(identifier));
        } catch (DomainException invalidFormat) {
            return Optional.empty();
        }
    }
}
