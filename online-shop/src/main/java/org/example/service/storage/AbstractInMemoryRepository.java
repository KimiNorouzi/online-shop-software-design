package org.example.service.storage;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.example.service.repository.Repository;

/**
 * Implements the basic {@link Repository} contract on top of an {@link InMemoryStore}.
 *
 * <p>Subclasses inherit exactly the operations of the {@code Repository} interface and
 * nothing more, so every in-memory repository can stand in for its interface without
 * surprising its clients (Liskov Substitution Principle). Extra operations, such as
 * deletion, are added only by the repositories whose interface asks for them.
 *
 * @param <I> the identity type
 * @param <T> the stored type
 */
public abstract class AbstractInMemoryRepository<I, T> implements Repository<I, T> {

    protected final InMemoryStore<I, T> store;

    protected AbstractInMemoryRepository(Function<T, I> idOf) {
        this.store = new InMemoryStore<>(Objects.requireNonNull(idOf, "idOf"));
    }

    @Override
    public T save(T record) {
        return store.save(record);
    }

    @Override
    public Optional<T> findById(I id) {
        return store.findById(id);
    }

    @Override
    public boolean existsById(I id) {
        return store.existsById(id);
    }

    @Override
    public List<T> findAll() {
        return store.findAll();
    }
}
