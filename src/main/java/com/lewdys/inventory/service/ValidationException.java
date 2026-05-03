package com.lewdys.inventory.service;

/** Exception used when user input is not valid. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
