package org.example.service.storage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

import org.example.service.repository.Repository;

/**
 * Keeps objects of one type in memory, indexed by their identity.
 *
 * <p>This replaces a database in the current phase. Objects are kept in insertion order, so
 * listings are stable. Saving an object whose id already exists replaces the stored one.
 *
 * @param <I> the identity type
 * @param <T> the stored type
 */
public class InMemoryRepository<I, T> implements Repository<I, T> {

    private final Map<I, T> records = new LinkedHashMap<>();
    private final Function<T, I> idOf;

    /** Creates an empty repository that reads each object's id with {@code idOf}. */
    public InMemoryRepository(Function<T, I> idOf) {
        this.idOf = Objects.requireNonNull(idOf, "idOf");
    }

    /**
     * Stores an object.
     *
     * <p>MODIFIES: this.
     * EFFECTS: After the call findById(id of record) returns record. Returns record.
     */
    @Override
    public T save(T record) {
        Objects.requireNonNull(record, "record");
        records.put(idOf.apply(record), record);
        return record;
    }

    @Override
    public Optional<T> findById(I id) {
        return Optional.ofNullable(records.get(id));
    }

    @Override
    public boolean existsById(I id) {
        return records.containsKey(id);
    }

    /** Returns all stored objects in insertion order, as an unmodifiable snapshot. */
    @Override
    public List<T> findAll() {
        return List.copyOf(records.values());
    }

    /** Returns the stored objects that satisfy {@code condition}, in insertion order. */
    public List<T> findAll(Predicate<? super T> condition) {
        return records.values().stream().filter(condition).toList();
    }

    public Optional<T> findFirst(Predicate<? super T> condition) {
        return records.values().stream().filter(condition).findFirst();
    }

    public boolean exists(Predicate<? super T> condition) {
        return records.values().stream().anyMatch(condition);
    }

    /**
     * Removes the object with the given id.
     *
     * <p>MODIFIES: this.
     * EFFECTS: Returns true if an object was removed; removing a missing id changes nothing.
     */
    public boolean deleteById(I id) {
        return records.remove(id) != null;
    }

    public int count() {
        return records.size();
    }
}
