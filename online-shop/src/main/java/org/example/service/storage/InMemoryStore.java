package org.example.service.storage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Keeps objects of one type in memory, indexed by their identity.
 *
 * <p>This is a storage helper, not a repository: repositories own one store and expose only
 * the operations their own interface allows (composition instead of inheritance). Objects
 * are kept in insertion order, so listings are stable. Saving an object whose id already
 * exists replaces the stored one.
 *
 * @param <I> the identity type
 * @param <T> the stored type
 */
final class InMemoryStore<I, T> {

    private final Map<I, T> records = new LinkedHashMap<>();
    private final Function<T, I> idOf;

    /** Creates an empty store that reads each object's id with {@code idOf}. */
    InMemoryStore(Function<T, I> idOf) {
        this.idOf = Objects.requireNonNull(idOf, "idOf");
    }

    T save(T record) {
        Objects.requireNonNull(record, "record");
        records.put(idOf.apply(record), record);
        return record;
    }

    Optional<T> findById(I id) {
        return Optional.ofNullable(records.get(id));
    }

    boolean existsById(I id) {
        return records.containsKey(id);
    }

    /** Returns all stored objects in insertion order, as an unmodifiable snapshot. */
    List<T> findAll() {
        return List.copyOf(records.values());
    }

    /** Returns the stored objects that satisfy {@code condition}, in insertion order. */
    List<T> findAll(Predicate<? super T> condition) {
        return records.values().stream().filter(condition).toList();
    }

    Optional<T> findFirst(Predicate<? super T> condition) {
        return records.values().stream().filter(condition).findFirst();
    }

    boolean exists(Predicate<? super T> condition) {
        return records.values().stream().anyMatch(condition);
    }

    /** Removes the object with the given id; returns true if one was removed. */
    boolean remove(I id) {
        return records.remove(id) != null;
    }
}
