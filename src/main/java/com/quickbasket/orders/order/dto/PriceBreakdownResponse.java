package com.quickbasket.orders.order.dto;

import java.util.List;

import com.quickbasket.orders.order.Order;
import com.quickbasket.orders.pricing.PriceBreakdown;

/** GET /api/orders/{id}/price-breakdown: how the total was reached. All amounts in cents. */
public record PriceBreakdownResponse(
        String orderId,
        long subtotalCents,
        List<String> promoCodesEntered,
        String appliedPromoCode,
        long discountCents,
        long deliveryFeeCents,
        long totalCents) {

    public static PriceBreakdownResponse from(Order order) {
        PriceBreakdown p = order.getPricing();
        return new PriceBreakdownResponse(
                order.getNumber(),
                p.getSubtotalCents(),
                order.getPromoCodesEntered(),
                p.getAppliedPromoCode(),
                p.getDiscountCents(),
                p.getDeliveryFeeCents(),
                p.getTotalCents());
    }
}
