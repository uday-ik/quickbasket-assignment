package com.quickbasket.orders.common;

/**
 * Thrown when a request is well-formed but breaks a business rule
 * (e.g. booking a slot that is full). Mapped to HTTP 409.
 * More specific rules have their own subclasses.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
