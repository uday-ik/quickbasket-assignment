package com.quickbasket.orders.inventory;

import com.quickbasket.orders.common.BusinessRuleException;

/** Checkout asked for more units than are available. Mapped to HTTP 409. */
public class OutOfStockException extends BusinessRuleException {

    public OutOfStockException(String sku, int requested, int available) {
        super("Not enough " + sku + " available: requested " + requested + ", available " + available);
    }
}
