package com.autoparts.orderManagement.exception;

/** Returned to the client as 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
