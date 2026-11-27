package com.quickbasket.orders.pricing;

import java.util.List;

import org.springframework.stereotype.Component;

import com.quickbasket.orders.order.OrderLine;

/**
 * "Buy 1 avocado, get 1 free". For every (buy + free) units of the product in the basket,
 * {@code free} of them cost nothing.
 */
@Component
public class BuyXGetYPromotion implements Promotion {

    @Override
    public PromoCode.Type type() {
        return PromoCode.Type.BUY_X_GET_Y;
    }

    @Override
    public long discountFor(PromoCode code, List<OrderLine> lines, long subtotalCents) {
        int groupSize = code.getBuyQuantity() + code.getFreeQuantity();
        long discount = 0;
        for (OrderLine line : lines) {
            if (line.getSku().equals(code.getSku())) {
                int freeUnits = (line.getQuantity() / groupSize) * code.getFreeQuantity();
                discount += freeUnits * line.getUnitPriceCents();
            }
        }
        return discount;
    }
}
