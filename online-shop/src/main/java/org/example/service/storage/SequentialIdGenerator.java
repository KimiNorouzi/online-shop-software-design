package org.example.service.storage;

import java.util.HashMap;
import java.util.Map;

import org.example.service.repository.IdGenerator;

/**
 * Produces readable, unique identifiers such as {@code P-1001} or {@code O-1002}.
 *
 * <p>Each prefix has its own counter, starting at {@link #FIRST_NUMBER}.
 */
public class SequentialIdGenerator implements IdGenerator {

    private static final int FIRST_NUMBER = 1001;

    private final Map<String, Integer> nextNumbers = new HashMap<>();

    /**
     * Returns the next identifier for a prefix.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Returns prefix + "-" + a number that was never returned before for prefix.
     */
    @Override
    public String next(String prefix) {
        int number = nextNumbers.getOrDefault(prefix, FIRST_NUMBER);
        nextNumbers.put(prefix, number + 1);
        return prefix + "-" + number;
    }
}
