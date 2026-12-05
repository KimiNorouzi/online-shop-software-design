package org.example.service.security;

/**
 * Produces random secrets: session tokens, recovery codes and gateway tracking codes.
 *
 * <p>Services ask this abstraction for randomness instead of creating their own
 * {@code SecureRandom}, so tests can supply predictable codes and the generation rule lives
 * in one place (Dependency Inversion Principle).
 */
public interface CodeGenerator {

    /**
     * Returns a string of random decimal digits.
     *
     * <p>REQUIRES: count &gt; 0.
     */
    String digits(int count);

    /**
     * Returns the hexadecimal form of random bytes (two characters per byte).
     *
     * <p>REQUIRES: byteCount &gt; 0.
     */
    String hex(int byteCount);
}
