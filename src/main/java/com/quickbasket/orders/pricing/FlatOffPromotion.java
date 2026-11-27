package com.quickbasket.orders.pricing;

import java.util.List;

import org.springframework.stereotype.Component;

import com.quickbasket.orders.order.OrderLine;

/** "$5 off when you spend $30 or more". */
@Component
public class FlatOffPromotion implements Promotion {

    @Override
    public PromoCode.Type type() {
        return PromoCode.Type.FLAT_OFF;
    }

    @Override
    public long discountFor(PromoCode code, List<OrderLine> lines, long subtotalCents) {
        if (subtotalCents < code.getMinSubtotalCents()) {
            return 0;
        }
        return code.getAmountOffCents();
    }
}
