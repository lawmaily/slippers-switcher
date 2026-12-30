package io.slippersswitcher.application;

/** An operational failure with a user-safe message; never include credentials. */
public class OperationException extends Exception {
    public OperationException(String message) {
        super(message);
    }

    public OperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
