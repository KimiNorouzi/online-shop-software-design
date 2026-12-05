package org.example.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Objects;

import org.example.model.user.Session;
import org.example.model.user.SessionToken;
import org.example.model.user.User;
import org.example.service.exception.AccessDeniedException;
import org.example.service.exception.AuthenticationException;
import org.example.service.repository.SessionRepository;
import org.example.service.repository.UserRepository;
import org.example.service.security.PasswordHasher;

/**
 * Logs users in and out and checks that every protected request comes from an active session.
 *
 * <p>Covers user stories 2 (login) and 3 (logout). The class implements two separate
 * interfaces: {@link Authenticator} for the terminal interface and {@link AccessGuard} for
 * the services that protect their operations.
 */
public class AuthService implements Authenticator, AccessGuard {

    private static final int TOKEN_BYTES = 24;
    private static final String INVALID_CREDENTIALS =
            "The e-mail/mobile number or password is incorrect.";

    private final UserRepository users;
    private final SessionRepository sessions;
    private final PasswordHasher passwordHasher;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository users, SessionRepository sessions,
            PasswordHasher passwordHasher, Clock clock) {
        this.users = Objects.requireNonNull(users, "users");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Opens a session for a user whose credentials are correct.
     *
     * <p>MODIFIES: the session store.
     * EFFECTS: Throws AuthenticationException if identifier or password is empty, if no
     * account has that e-mail or mobile number, or if the password is wrong (the message
     * does not reveal which). Otherwise stores and returns a new active session.
     */
    @Override
    public Session login(String identifier, String rawPassword) {
        if (isBlank(identifier) || isBlank(rawPassword)) {
            throw new AuthenticationException(
                    "E-mail/mobile number and password must not be empty.");
        }
        User user = users.findByLoginIdentifier(identifier.trim())
                .orElseThrow(() -> new AuthenticationException(INVALID_CREDENTIALS));
        if (!passwordHasher.matches(rawPassword, user.passwordHash())) {
            throw new AuthenticationException(INVALID_CREDENTIALS);
        }
        Session session = new Session(newToken(), user.id(), now());
        return sessions.save(session);
    }

    /**
     * Ends a session.
     *
     * <p>MODIFIES: the session with this token.
     * EFFECTS: Throws AuthenticationException if the token does not belong to an active
     * session; otherwise ends it, so later requests with the token are rejected.
     */
    @Override
    public void logout(SessionToken token) {
        requireActiveSession(token).end(now());
    }

    /**
     * Returns the user of an active session.
     *
     * <p>EFFECTS: Throws AuthenticationException if the token is null, unknown or ended.
     */
    @Override
    public User requireUser(SessionToken token) {
        Session session = requireActiveSession(token);
        return users.findById(session.userId())
                .orElseThrow(() -> new AuthenticationException("Account no longer exists."));
    }

    /**
     * Returns the user of an active session if that user is a manager.
     *
     * <p>EFFECTS: Throws AuthenticationException as requireUser does, and
     * AccessDeniedException if the user is not a manager.
     */
    @Override
    public User requireManager(SessionToken token) {
        User user = requireUser(token);
        if (!user.isManager()) {
            throw new AccessDeniedException("Only managers can perform this operation.");
        }
        return user;
    }

    @Override
    public boolean isActive(SessionToken token) {
        return token != null
                && sessions.findById(token).map(Session::isActive).orElse(false);
    }

    private Session requireActiveSession(SessionToken token) {
        if (token == null) {
            throw new AuthenticationException("Please log in first.");
        }
        Session session = sessions.findById(token)
                .orElseThrow(() -> new AuthenticationException("Please log in first."));
        if (!session.isActive()) {
            throw new AuthenticationException("Your session has ended; please log in again.");
        }
        return session;
    }

    private SessionToken newToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        return new SessionToken(HexFormat.of().formatHex(bytes));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
