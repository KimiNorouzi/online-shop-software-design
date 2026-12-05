package org.example.model.user;

import org.example.model.common.DomainException;

/**
 * The stored, one-way protected form of a password together with its salt.
 *
 * <p>The raw password never enters the model; only this value is kept in a user account.
 * {@link #toString()} is overridden so the hash is never printed by accident.
 *
 * @param hash the encoded hash
 * @param salt the encoded random salt used to compute the hash
 */
public record PasswordHash(String hash, String salt) {

    public PasswordHash {
        if (hash == null || hash.isBlank() || salt == null || salt.isBlank()) {
            throw new DomainException("Password hash and salt are required.");
        }
    }

    @Override
    public String toString() {
        return "PasswordHash[protected]";
    }
}
