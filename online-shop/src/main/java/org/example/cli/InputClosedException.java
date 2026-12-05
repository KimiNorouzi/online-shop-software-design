package org.example.cli;

/** Raised when the terminal input ends (for example Ctrl+D), so the program can stop cleanly. */
public class InputClosedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InputClosedException() {
        super("Input closed.");
    }
}
