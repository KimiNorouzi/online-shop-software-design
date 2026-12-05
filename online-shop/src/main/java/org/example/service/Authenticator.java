package org.example.service;

import org.example.model.user.Session;
import org.example.model.user.SessionToken;

/**
 * Opens and closes login sessions. Used by the terminal interface, which lets people log in
 * and out, but by none of the use-case services.
 */
public interface Authenticator {

    /**
     * Opens a session for a user whose credentials are correct.
     *
     * <p>EFFECTS: Throws AuthenticationException if identifier or password is empty or
     * wrong (the message does not reveal which). Otherwise returns a new active session.
     */
    Session login(String identifier, String rawPassword);

    /**
     * Ends a session.
     *
     * <p>EFFECTS: Throws AuthenticationException if the token does not belong to an active
     * session; otherwise ends it, so later requests with the token are rejected.
     */
    void logout(SessionToken token);

    /** Returns true if the token belongs to an active session. */
    boolean isActive(SessionToken token);
}
