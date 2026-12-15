package com.devconnect.DevConnect.service.exception;

/**
 * Thrown when a request violates required field or domain constraints.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}

