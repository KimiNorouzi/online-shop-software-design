package org.example.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

import org.example.model.common.DomainException;
import org.example.model.user.Email;
import org.example.model.user.PasswordPolicy;
import org.example.model.user.PasswordResetCode;
import org.example.model.user.PhoneNumber;
import org.example.model.user.Role;
import org.example.model.user.User;
import org.example.model.user.UserId;
import org.example.model.user.UserProfile;
import org.example.service.dto.RegistrationRequest;
import org.example.service.exception.ConflictException;
import org.example.service.exception.NotFoundException;
import org.example.service.notification.NotificationOutbox;
import org.example.service.security.PasswordHasher;
import org.example.service.storage.IdGenerator;
import org.example.service.storage.InMemoryRepository;
import org.example.service.storage.UserRepository;

/**
 * Creates accounts and lets customers recover a forgotten password.
 *
 * <p>Covers user stories 1 (sign-up) and 4 (forgotten password).
 */
public class AccountService {

    private static final Duration RESET_CODE_LIFETIME = Duration.ofMinutes(10);
    private static final int RESET_CODE_DIGITS = 6;

    private final UserRepository users;
    private final InMemoryRepository<UserId, PasswordResetCode> resetCodes;
    private final PasswordHasher passwordHasher;
    private final NotificationOutbox outbox;
    private final IdGenerator ids;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public AccountService(UserRepository users,
            InMemoryRepository<UserId, PasswordResetCode> resetCodes,
            PasswordHasher passwordHasher, NotificationOutbox outbox, IdGenerator ids,
            Clock clock) {
        this.users = Objects.requireNonNull(users, "users");
        this.resetCodes = Objects.requireNonNull(resetCodes, "resetCodes");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher");
        this.outbox = Objects.requireNonNull(outbox, "outbox");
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

    /**
     * Sends a one-time recovery code to a registered e-mail or mobile number.
     *
     * <p>MODIFIES: the reset-code store and the outbox.
     * EFFECTS: Throws NotFoundException if no account uses identifier. Otherwise replaces
     * any earlier code of that account with a new six-digit code that expires in ten minutes,
     * sends it to identifier and returns the address it was sent to.
     */
    public String requestPasswordReset(String identifier) {
        User user = findRegisteredUser(identifier);
        String code = newResetCode();
        LocalDateTime expiresAt = now().plus(RESET_CODE_LIFETIME);
        resetCodes.save(new PasswordResetCode(user.id(), code, expiresAt));
        String destination = identifier.trim();
        outbox.send(destination, "Password recovery",
                "Your recovery code is " + code + ". It is valid for 10 minutes.");
        return destination;
    }

    /**
     * Sets a new password using a recovery code.
     *
     * <p>MODIFIES: the user and its reset code.
     * EFFECTS: Throws NotFoundException if no account uses identifier, DomainException if
     * the code is wrong, used or expired, or if the new password breaks the policy.
     * Otherwise stores the hash of the new password and makes the code unusable.
     */
    public void resetPassword(String identifier, String code, String newRawPassword) {
        User user = findRegisteredUser(identifier);
        PasswordResetCode resetCode = resetCodes.findById(user.id())
                .orElseThrow(() -> new DomainException("No recovery code was requested."));
        PasswordPolicy.validate(newRawPassword);
        resetCode.consume(code == null ? "" : code.trim(), now());
        user.changePassword(passwordHasher.hash(newRawPassword));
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
                passwordHasher.hash(request.rawPassword()), role, now());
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

    private User findRegisteredUser(String identifier) {
        if (isBlank(identifier)) {
            throw new DomainException("Enter your e-mail address or mobile number.");
        }
        return users.findByLoginIdentifier(identifier.trim())
                .orElseThrow(() -> new NotFoundException(
                        "No account is registered with this e-mail or mobile number."));
    }

    private String newResetCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < RESET_CODE_DIGITS; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
