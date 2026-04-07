package com.training.exception;

/**
 * Standard error response DTO for API error responses.
 */
public class ErrorResponse {
    
    /**
     * Error type or message.
     */
    private String error;
    
    /**
     * Detailed error message.
     */
    private String message;
    
    /**
     * Constructs an ErrorResponse with error type and message.
     * 
     * @param error the error type
     * @param message the error message
     */
    public ErrorResponse(String error, String message) {
        this.error = error;
        this.message = message;
    }
    
    /**
     * Gets the error type.
     * @return the error type
     */
    public String getError() {
        return error;
    }
    
    /**
     * Sets the error type.
     * @param error the error type to set
     */
    public void setError(String error) {
        this.error = error;
    }
    
    /**
     * Gets the error message.
     * @return the error message
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Sets the error message.
     * @param message the error message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }
}
