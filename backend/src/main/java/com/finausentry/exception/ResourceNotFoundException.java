package com.finausentry.exception;

/**
 * Thrown when a requested entity (Transaction, Alert, Case, Rule, or User)
 * does not exist in the FINAUSENTRY database.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
