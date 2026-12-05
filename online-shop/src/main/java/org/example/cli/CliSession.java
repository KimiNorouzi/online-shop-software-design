package org.example.cli;

import java.util.Optional;

import org.example.model.user.Role;
import org.example.model.user.Session;
import org.example.model.user.SessionToken;
import org.example.model.user.UserProfile;

/**
 * Remembers who is using the terminal right now: nobody (a guest), a customer or a manager.
 *
 * <p>Only the session token is kept here; the service layer decides on every request
 * whether the token is still valid.
 */
public class CliSession {

    private SessionToken token;
    private Role role;
    private String displayName;

    public boolean isLoggedIn() {
        return token != null;
    }

    public boolean isManager() {
        return role == Role.MANAGER;
    }

    /** Returns the role of the logged-in user, or empty for a guest. */
    public Optional<Role> role() {
        return Optional.ofNullable(role);
    }

    public Optional<SessionToken> token() {
        return Optional.ofNullable(token);
    }

    /** Returns the token of the logged-in user; only valid while isLoggedIn() is true. */
    public SessionToken requireToken() {
        return token().orElseThrow(() -> new IllegalStateException("Nobody is logged in."));
    }

    public String displayName() {
        return displayName == null ? "Guest" : displayName;
    }

    /** Remembers a successful login. */
    public void start(Session session, UserProfile profile) {
        this.token = session.token();
        this.role = profile.role();
        this.displayName = profile.fullName();
    }

    /** Forgets the logged-in user. */
    public void clear() {
        this.token = null;
        this.role = null;
        this.displayName = null;
    }
}
