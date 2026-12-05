package org.example.service;

import org.example.model.user.SessionToken;
import org.example.model.user.User;

/**
 * Checks that a request comes from an active session, and optionally from a manager.
 *
 * <p>This is the only part of authentication that the use-case services need. Giving them
 * this small interface instead of the whole AuthService means they no longer depend on
 * login and logout operations they never call (Interface Segregation Principle).
 */
public interface AccessGuard {

    /**
     * Returns the user of an active session.
     *
     * <p>EFFECTS: Throws AuthenticationException if the token is null, unknown or ended.
     */
    User requireUser(SessionToken token);

    /**
     * Returns the user of an active session if that user is a manager.
     *
     * <p>EFFECTS: Throws AuthenticationException as requireUser does, and
     * AccessDeniedException if the user is not a manager.
     */
    User requireManager(SessionToken token);
}
