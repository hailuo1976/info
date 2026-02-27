package com.company.audit.pom;

/**
 * Exception class for POM parsing errors.
 * 
 * <p>This exception is thrown when POM parsing operations fail.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class PomParseException extends Exception {

    /**
     * Creates a PomParseException with the specified message.
     *
     * @param message The error message
     */
    public PomParseException(String message) {
        super(message);
    }

    /**
     * Creates a PomParseException with the specified message and cause.
     *
     * @param message The error message
     * @param cause   The cause of the exception
     */
    public PomParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
