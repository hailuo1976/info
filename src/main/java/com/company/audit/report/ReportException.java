package com.company.audit.report;

/**
 * Exception class for report generation errors.
 * 
 * <p>This exception is thrown when report generation fails.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class ReportException extends Exception {

    /**
     * Creates a ReportException with the specified message.
     *
     * @param message The error message
     */
    public ReportException(String message) {
        super(message);
    }

    /**
     * Creates a ReportException with the specified message and cause.
     *
     * @param message The error message
     * @param cause   The cause of the exception
     */
    public ReportException(String message, Throwable cause) {
        super(message, cause);
    }
}
