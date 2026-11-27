package com.quickbasket.orders.order;

import java.time.Instant;

/** Published by OrderStateMachine whenever an order reaches CONFIRMED. */
public record OrderConfirmedEvent(Long orderId, String orderNumber, Long customerId, Instant confirmedAt) {
}
