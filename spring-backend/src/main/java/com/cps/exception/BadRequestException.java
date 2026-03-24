package com.cps.exception;



public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

/**
 * Global Exception Handler
 */
