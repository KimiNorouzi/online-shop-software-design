package org.example.service.exception;

/**
 * Raised when a request conflicts with existing data, for example registering an e-mail
 * address that already belongs to another account.
 */
public class ConflictException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public ConflictException(String message) {
        super(message);
    }
}
