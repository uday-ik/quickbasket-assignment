package com.quickbasket.orders.refund;

import org.springframework.stereotype.Component;

import com.quickbasket.orders.order.Order;
import com.quickbasket.orders.pricing.PriceBreakdown;

/**
 * Works out how much money goes back to the customer when an order is cancelled.
 * Called by OrderService.cancel before the status changes. Orders that are already
 * packed never get here: OrderStateMachine does not allow PACKED -> CANCELLED.
 */
@Component
public class RefundCalculator {

    public long refundFor(Order order) {
        if (!order.isPaid()) {
            return 0; // never charged, nothing to send back
        }
        PriceBreakdown pricing = order.getPricing();
        long refund = pricing.merchandiseTotalCents();
        return Math.min(refund, pricing.getTotalCents());
    }
}
