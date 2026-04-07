package com.training.exception;

/**
 * Exception thrown when a policy is not found.
 * Used when attempting to retrieve or modify a non-existent policy.
 */
public class PolicyNotFoundException extends RuntimeException {
    
    /**
     * Constructs a new PolicyNotFoundException with the specified message.
     * @param message the detail message
     */
    public PolicyNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new PolicyNotFoundException with the specified message and cause.
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public PolicyNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
