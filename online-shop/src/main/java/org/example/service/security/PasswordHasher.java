package org.example.service.security;

import org.example.model.user.PasswordHash;

/** Turns raw passwords into stored hashes and checks raw passwords against them. */
public interface PasswordHasher {

    /**
     * Hashes a raw password with a fresh random salt.
     *
     * <p>REQUIRES: rawPassword is non-null.
     * EFFECTS: Returns a hash from which the raw password cannot be recovered.
     */
    PasswordHash hash(String rawPassword);

    /**
     * Checks a raw password.
     *
     * <p>EFFECTS: Returns true exactly when hash(rawPassword) would have produced the same
     * hash with the salt stored in {@code stored}.
     */
    boolean matches(String rawPassword, PasswordHash stored);
}
