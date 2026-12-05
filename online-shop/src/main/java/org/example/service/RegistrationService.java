package org.example.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

import org.example.model.common.DomainException;
import org.example.model.user.Email;
import org.example.model.user.PasswordPolicy;
import org.example.model.user.PhoneNumber;
import org.example.model.user.Role;
import org.example.model.user.User;
import org.example.model.user.UserId;
import org.example.model.user.UserProfile;
import org.example.service.dto.RegistrationRequest;
import org.example.service.exception.ConflictException;
import org.example.service.repository.IdGenerator;
import org.example.service.repository.UserRepository;
import org.example.service.security.PasswordHasher;

/**
 * Creates customer and manager accounts.
 *
 * <p>Covers user story 1 (sign-up). Password recovery used to live in the same class
 * (AccountService); it changes for different reasons, so it now has its own
 * {@link PasswordRecoveryService} (Single Responsibility Principle).
 */
public class RegistrationService {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final IdGenerator ids;
    private final Clock clock;

    public RegistrationService(UserRepository users, PasswordHasher passwordHasher,
            IdGenerator ids, Clock clock) {
        this.users = Objects.requireNonNull(users, "users");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher");
        this.ids = Objects.requireNonNull(ids, "ids");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Registers a guest as a new customer.
     *
     * <p>MODIFIES: the user store.
     * EFFECTS: Throws DomainException if the name is empty, both e-mail and mobile are
     * empty, the e-mail or mobile has an invalid format, or the password breaks the password
     * policy. Throws ConflictException if the e-mail or mobile is already registered.
     * Otherwise stores a CUSTOMER account whose password is kept only as a salted hash and
     * returns its profile.
     */
    public UserProfile register(RegistrationRequest request) {
        return createAccount(request, Role.CUSTOMER);
    }

    /**
     * Creates a manager account. Used when the application starts, never by customers.
     *
     * <p>EFFECTS: Same as register, except that the new account has role MANAGER.
     */
    public UserProfile createManager(RegistrationRequest request) {
        return createAccount(request, Role.MANAGER);
    }

    private UserProfile createAccount(RegistrationRequest request, Role role) {
        Objects.requireNonNull(request, "request");
        Email email = isBlank(request.email()) ? null : new Email(request.email());
        PhoneNumber phone = isBlank(request.phone()) ? null : new PhoneNumber(request.phone());
        if (email == null && phone == null) {
            throw new DomainException("Enter an e-mail address or a mobile number.");
        }
        ensureContactIsFree(email, phone);
        PasswordPolicy.validate(request.rawPassword());
        User user = User.register(new UserId(ids.next("U")), request.fullName(), email, phone,
                passwordHasher.hash(request.rawPassword()), role, LocalDateTime.now(clock));
        users.save(user);
        return user.profile();
    }

    private void ensureContactIsFree(Email email, PhoneNumber phone) {
        if (email != null && users.findByEmail(email).isPresent()) {
            throw new ConflictException("This e-mail address is already registered.");
        }
        if (phone != null && users.findByPhone(phone).isPresent()) {
            throw new ConflictException("This mobile number is already registered.");
        }
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
