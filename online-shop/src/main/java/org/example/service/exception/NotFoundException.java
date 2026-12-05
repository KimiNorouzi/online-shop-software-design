package org.example.service.exception;

/** Raised when a requested record (product, order, category, ...) does not exist. */
public class NotFoundException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
