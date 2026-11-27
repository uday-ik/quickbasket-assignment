package com.quickbasket.orders.pricing;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.quickbasket.orders.order.OrderLine;

/**
 * Decides which promo code, if any, an order gets.
 *
 * Every code the customer entered is evaluated with its strategy, and the one that
 * saves the customer the most is applied. Only that one: codes are never combined.
 * On a tie, the code entered first wins.
 */
@Component
public class PromotionEngine {

    /** The result: which code won and how much it takes off. NONE when nothing applies. */
    public record Applied(String code, long discountCents) {
        public static final Applied NONE = new Applied(null, 0);
    }

    private final Map<PromoCode.Type, Promotion> strategies = new EnumMap<>(PromoCode.Type.class);

    /** Spring passes in every Promotion bean (PercentOff, FlatOff, BuyXGetY). */
    public PromotionEngine(List<Promotion> promotions) {
        for (Promotion promotion : promotions) {
            strategies.put(promotion.type(), promotion);
        }
    }

    public Applied best(List<PromoCode> codes, List<OrderLine> lines, long subtotalCents) {
        Applied best = Applied.NONE;
        for (PromoCode code : codes) {
            long discount = strategies.get(code.getType()).discountFor(code, lines, subtotalCents);
            discount = Math.min(discount, subtotalCents);   // never more than the basket is worth
            if (discount > best.discountCents()) {
                best = new Applied(code.getCode(), discount);
            }
        }
        return best;
    }
}
