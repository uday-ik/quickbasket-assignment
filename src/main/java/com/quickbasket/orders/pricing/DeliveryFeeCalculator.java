package com.quickbasket.orders.pricing;

import org.springframework.stereotype.Component;

import com.quickbasket.orders.common.QuickBasketProperties;

/**
 * Works out the delivery fee. The fee and the free-delivery threshold come from
 * quickbasket.delivery.* in application.yml.
 */
@Component
public class DeliveryFeeCalculator {

    private final QuickBasketProperties.Delivery settings;

    public DeliveryFeeCalculator(QuickBasketProperties properties) {
        this.settings = properties.delivery();
    }

    /**
     * @param discountedSubtotalCents the basket subtotal after the promotion has been taken off
     */
    public long feeFor(long discountedSubtotalCents) {
        if (discountedSubtotalCents >= settings.freeThresholdCents()) {
            return 0;
        }
        return settings.feeCents();
    }
}
