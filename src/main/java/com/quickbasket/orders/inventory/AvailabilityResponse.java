package com.quickbasket.orders.inventory;

/**
 * Stock position for one product.
 * onHand = units in the store, reserved = units held for unpaid orders, available = what can still be ordered.
 */
public record AvailabilityResponse(String sku, int onHand, int reserved, int available) {
}
