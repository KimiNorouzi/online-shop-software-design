package org.example.model.common;

/**
 * Signals that an operation would break a business rule of the domain.
 *
 * <p>Model classes throw this exception when a value is invalid (for example a negative
 * price) or when a state change is not allowed (for example paying an order twice).
 */
public class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DomainException(String message) {
        super(message);
    }
}
