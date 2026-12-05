package org.example.service.exception;

/**
 * The base type of errors raised by the service layer, such as a missing record or a
 * request from a user who is not allowed to perform it.
 */
public abstract class ServiceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected ServiceException(String message) {
        super(message);
    }
}
