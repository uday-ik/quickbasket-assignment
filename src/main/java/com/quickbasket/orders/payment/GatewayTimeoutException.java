package com.quickbasket.orders.payment;

/** The payment processor did not answer in time. Mapped to HTTP 503 if retries run out. */
public class GatewayTimeoutException extends RuntimeException {

    public GatewayTimeoutException(String message) {
        super(message);
    }
}
