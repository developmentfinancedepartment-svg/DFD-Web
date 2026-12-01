package com.logic.springjwt.ExceptionHandler;

/**
 * Thrown when a CMS user attempts to sign in before verifying their email address
 * via the activation link dispatched to their official inbox.
 */
public class EmailNotVerifiedException extends RuntimeException {

    public static final String DEFAULT_MESSAGE =
            "Please verify your email address via the activation link sent to your inbox before signing in.";

    public EmailNotVerifiedException() {
        super(DEFAULT_MESSAGE);
    }

    public EmailNotVerifiedException(String message) {
        super(message);
    }
}
