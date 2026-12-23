package com.autoparts.orderManagement.exception;

/** A valid request that breaks a business rule. Returned to the client as 409. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
