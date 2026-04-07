package com.training.exception;

/**
 * Exception thrown when a business rule violation occurs.
 * Used for conflicts like attempting to update a cancelled policy.
 */
public class InvalidPolicyOperationException extends RuntimeException {
    
    /**
     * Constructs a new InvalidPolicyOperationException with the specified message.
     * @param message the detail message
     */
    public InvalidPolicyOperationException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new InvalidPolicyOperationException with the specified message and cause.
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public InvalidPolicyOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
