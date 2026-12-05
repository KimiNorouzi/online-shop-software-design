package org.example.service.repository;

import java.util.List;
import java.util.Optional;

/**
 * The basic storage operations that every repository offers.
 *
 * <p>Services depend on this abstraction and its sub-interfaces only, never on a concrete
 * storage technology (Dependency Inversion Principle). Deleting is deliberately not part of
 * this contract, because most records of the shop (orders, payments, products, ...) must
 * never be removed; repositories that do allow deletion say so in their own interface.
 *
 * @param <I> the identity type
 * @param <T> the stored type
 */
public interface Repository<I, T> {

    /**
     * Stores a record, replacing any record with the same identity.
     *
     * <p>EFFECTS: After the call findById(id of record) returns record. Returns record.
     */
    T save(T record);

    Optional<T> findById(I id);

    boolean existsById(I id);

    /** Returns every stored record in insertion order. */
    List<T> findAll();
}
