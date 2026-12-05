package org.example.service.repository;

/** Produces readable, unique identifiers such as {@code P-1001} or {@code O-1002}. */
public interface IdGenerator {

    /**
     * Returns the next identifier for a prefix.
     *
     * <p>EFFECTS: Returns prefix + "-" + a value that was never returned before for prefix.
     */
    String next(String prefix);
}
