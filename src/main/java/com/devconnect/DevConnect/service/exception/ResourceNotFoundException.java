package com.devconnect.DevConnect.service.exception;

/**
 * Thrown when a requested domain entity does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

