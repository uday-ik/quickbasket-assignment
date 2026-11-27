package com.quickbasket.orders.pricing;

import java.util.List;

import com.quickbasket.orders.order.OrderLine;

/**
 * One kind of promotion (a strategy). Each implementation is a Spring bean;
 * PromotionEngine receives all of them as a List and picks the right one by {@link #type()}.
 */
public interface Promotion {

    /** Which PromoCode.Type this strategy handles. */
    PromoCode.Type type();

    /** The discount in cents this code would give the basket, or 0 if the basket does not qualify. */
    long discountFor(PromoCode code, List<OrderLine> lines, long subtotalCents);
}
