package org.example.service.exception;

/**
 * Raised when login fails or when a request comes without a valid, active session.
 *
 * <p>The message never tells which part of the credentials was wrong.
 */
public class AuthenticationException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
