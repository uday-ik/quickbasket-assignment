package com.quickbasket.orders.pricing;

import java.util.List;

import org.springframework.stereotype.Component;

import com.quickbasket.orders.order.OrderLine;

/** "15% off your basket". Fractions of a cent are dropped, so the discount rounds down. */
@Component
public class PercentOffPromotion implements Promotion {

    @Override
    public PromoCode.Type type() {
        return PromoCode.Type.PERCENT_OFF;
    }

    @Override
    public long discountFor(PromoCode code, List<OrderLine> lines, long subtotalCents) {
        if (subtotalCents < code.getMinSubtotalCents()) {
            return 0;
        }
        return Math.floorDiv(subtotalCents * code.getPercentOff(), 100);
    }
}
