package com.quickbasket.orders.pricing;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * The money side of an order, worked out once at checkout by PricingService
 * and stored on the order. All amounts are US cents.
 *
 * totalCents = subtotalCents - discountCents + deliveryFeeCents
 */
@Embeddable
public class PriceBreakdown {

    /** Sum of every line (unit price x quantity). */
    @Column(nullable = false)
    private long subtotalCents;

    /** The promo code that was applied, or null if none was. */
    private String appliedPromoCode;

    @Column(nullable = false)
    private long discountCents;

    @Column(nullable = false)
    private long deliveryFeeCents;

    @Column(nullable = false)
    private long totalCents;

    protected PriceBreakdown() {
        // required by JPA
    }

    public PriceBreakdown(long subtotalCents, String appliedPromoCode, long discountCents, long deliveryFeeCents) {
        this.subtotalCents = subtotalCents;
        this.appliedPromoCode = appliedPromoCode;
        this.discountCents = discountCents;
        this.deliveryFeeCents = deliveryFeeCents;
        this.totalCents = subtotalCents - discountCents + deliveryFeeCents;
    }

    /** The groceries themselves after the promotion: subtotal minus discount, without delivery. */
    public long merchandiseTotalCents() {
        return subtotalCents - discountCents;
    }

    public long getSubtotalCents() {
        return subtotalCents;
    }

    public String getAppliedPromoCode() {
        return appliedPromoCode;
    }

    public long getDiscountCents() {
        return discountCents;
    }

    public long getDeliveryFeeCents() {
        return deliveryFeeCents;
    }

    public long getTotalCents() {
        return totalCents;
    }
}
