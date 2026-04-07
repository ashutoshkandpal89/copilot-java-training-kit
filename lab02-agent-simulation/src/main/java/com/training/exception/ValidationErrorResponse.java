package com.training.exception;

import java.util.Map;

/**
 * Validation error response DTO for field-level validation error responses.
 */
public class ValidationErrorResponse {
    
    /**
     * Error message.
     */
    private String error;
    
    /**
     * Map of field names to validation error messages.
     */
    private Map<String, String> fieldErrors;
    
    /**
     * Constructs a ValidationErrorResponse with error message and field errors.
     * 
     * @param error the error message
     * @param fieldErrors the map of field-level errors
     */
    public ValidationErrorResponse(String error, Map<String, String> fieldErrors) {
        this.error = error;
        this.fieldErrors = fieldErrors;
    }
    
    /**
     * Gets the error message.
     * @return the error message
     */
    public String getError() {
        return error;
    }
    
    /**
     * Sets the error message.
     * @param error the error message to set
     */
    public void setError(String error) {
        this.error = error;
    }
    
    /**
     * Gets the field errors map.
     * @return the field errors
     */
    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
    
    /**
     * Sets the field errors map.
     * @param fieldErrors the field errors to set
     */
    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }
}
