package com.mplad.fraud.exception;

/**
 * Custom exception thrown when an entity (work, alert, user) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
