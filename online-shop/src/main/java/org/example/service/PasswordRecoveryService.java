package org.example.service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

import org.example.model.common.DomainException;
import org.example.model.user.PasswordPolicy;
import org.example.model.user.PasswordResetCode;
import org.example.model.user.User;
import org.example.service.exception.NotFoundException;
import org.example.service.notification.NotificationSender;
import org.example.service.repository.ResetCodeRepository;
import org.example.service.repository.UserRepository;
import org.example.service.security.CodeGenerator;
import org.example.service.security.PasswordHasher;

/**
 * Lets customers recover a forgotten password with a one-time code.
 *
 * <p>Covers user story 4 (forgotten password).
 */
public class PasswordRecoveryService {

    private static final Duration RESET_CODE_LIFETIME = Duration.ofMinutes(10);
    private static final int RESET_CODE_DIGITS = 6;

    private final UserRepository users;
    private final ResetCodeRepository resetCodes;
    private final PasswordHasher passwordHasher;
    private final NotificationSender notifications;
    private final CodeGenerator codes;
    private final Clock clock;

    public PasswordRecoveryService(UserRepository users, ResetCodeRepository resetCodes,
            PasswordHasher passwordHasher, NotificationSender notifications, CodeGenerator codes,
            Clock clock) {
        this.users = Objects.requireNonNull(users, "users");
        this.resetCodes = Objects.requireNonNull(resetCodes, "resetCodes");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher");
        this.notifications = Objects.requireNonNull(notifications, "notifications");
        this.codes = Objects.requireNonNull(codes, "codes");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Sends a one-time recovery code to a registered e-mail or mobile number.
     *
     * <p>MODIFIES: the reset-code store; sends a notification.
     * EFFECTS: Throws NotFoundException if no account uses identifier. Otherwise replaces
     * any earlier code of that account with a new six-digit code that expires in ten minutes,
     * sends it to identifier and returns the address it was sent to.
     */
    public String requestPasswordReset(String identifier) {
        User user = findRegisteredUser(identifier);
        String code = codes.digits(RESET_CODE_DIGITS);
        LocalDateTime expiresAt = now().plus(RESET_CODE_LIFETIME);
        resetCodes.save(new PasswordResetCode(user.id(), code, expiresAt));
        String destination = identifier.trim();
        notifications.send(destination, "Password recovery",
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

    private User findRegisteredUser(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            throw new DomainException("Enter your e-mail address or mobile number.");
        }
        return users.findByLoginIdentifier(identifier.trim())
                .orElseThrow(() -> new NotFoundException(
                        "No account is registered with this e-mail or mobile number."));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
