package com.quickbasket.orders.payment;

/** The card was refused. Mapped to HTTP 402; the order stays PENDING_PAYMENT. */
public class PaymentDeclinedException extends RuntimeException {

    public PaymentDeclinedException(String orderNumber, String reason) {
        super("Payment for order " + orderNumber + " was declined: " + reason);
    }
}
