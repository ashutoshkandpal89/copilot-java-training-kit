package com.training.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for REST API errors.
 * Handles all custom exceptions and validation errors with appropriate HTTP responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * Handles PolicyNotFoundException.
     * Returns 404 Not Found with error message.
     * 
     * @param ex the PolicyNotFoundException
     * @return 404 response with error message
     */
    @ExceptionHandler(PolicyNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePolicyNotFoundException(PolicyNotFoundException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                "Not Found",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
    
    /**
     * Handles InvalidPolicyOperationException.
     * Returns 409 Conflict for business rule violations.
     * 
     * @param ex the InvalidPolicyOperationException
     * @return 409 response with error message
     */
    @ExceptionHandler(InvalidPolicyOperationException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPolicyOperationException(
            InvalidPolicyOperationException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                "Conflict",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }
    
    /**
     * Handles bean validation errors.
     * Returns 400 Bad Request with field-level validation errors.
     * 
     * @param ex the MethodArgumentNotValidException
     * @return 400 response with field errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult()
                .getAllErrors()
                .forEach(error -> {
                    String fieldName = ((FieldError) error).getField();
                    String errorMessage = error.getDefaultMessage();
                    errors.put(fieldName, errorMessage);
                });
        
        ValidationErrorResponse response = new ValidationErrorResponse(
                "Validation Failed",
                errors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * Handles IllegalArgumentException.
     * Returns 400 Bad Request for invalid arguments (e.g., date validation).
     * 
     * @param ex the IllegalArgumentException
     * @return 400 response with error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                "Bad Request",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    
    /**
     * Handles all other unexpected exceptions.
     * Returns 500 Internal Server Error.
     * 
     * @param ex the Exception
     * @return 500 response with error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                "Internal Server Error",
                "An unexpected error occurred"
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
