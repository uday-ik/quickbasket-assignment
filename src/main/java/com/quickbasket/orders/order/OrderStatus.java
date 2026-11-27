package com.quickbasket.orders.order;

/**
 * Where an order is in its life. The allowed moves between statuses are
 * defined in one place: {@link OrderStateMachine}.
 */
public enum OrderStatus {
    /** Checked out, stock reserved, waiting for the customer to pay. */
    PENDING_PAYMENT,
    /** Paid, but held for a manual check by the ops team before we confirm. */
    UNDER_REVIEW,
    /** Paid and accepted; waiting to be picked and packed. */
    CONFIRMED,
    /** Bagged at the store. */
    PACKED,
    /** With a rider. */
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}
