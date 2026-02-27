package com.company.audit.git;

/**
 * Exception class for Git-related errors.
 * 
 * <p>This exception is thrown when Git operations fail.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class GitException extends Exception {

    /**
     * Creates a GitException with the specified message.
     *
     * @param message The error message
     */
    public GitException(String message) {
        super(message);
    }

    /**
     * Creates a GitException with the specified message and cause.
     *
     * @param message The error message
     * @param cause   The cause of the exception
     */
    public GitException(String message, Throwable cause) {
        super(message, cause);
    }
}
