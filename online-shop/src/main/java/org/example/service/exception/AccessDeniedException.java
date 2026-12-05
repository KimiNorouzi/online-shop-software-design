package org.example.service.exception;

/**
 * Raised when a logged-in user asks for something he is not allowed to do, such as a
 * customer opening the management panel or another customer's order.
 */
public class AccessDeniedException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public AccessDeniedException(String message) {
        super(message);
    }
}
