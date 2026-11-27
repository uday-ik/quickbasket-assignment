package com.quickbasket.orders.pricing;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbasket.orders.order.OrderLine;

/**
 * Prices a basket, in this order:
 * subtotal -> promotion discount -> delivery fee -> total.
 */
@Service
@Transactional(readOnly = true)
public class PricingService {

    private final PromoCodeRepository promoCodes;
    private final PromotionEngine promotionEngine;
    private final DeliveryFeeCalculator deliveryFees;

    public PricingService(PromoCodeRepository promoCodes, PromotionEngine promotionEngine,
                          DeliveryFeeCalculator deliveryFees) {
        this.promoCodes = promoCodes;
        this.promotionEngine = promotionEngine;
        this.deliveryFees = deliveryFees;
    }

    public PriceBreakdown price(List<OrderLine> lines, List<String> enteredCodes) {
        long subtotal = lines.stream().mapToLong(OrderLine::lineTotalCents).sum();

        PromotionEngine.Applied promotion = promotionEngine.best(knownActiveCodes(enteredCodes), lines, subtotal);

        long fee = deliveryFees.feeFor(subtotal - promotion.discountCents());

        return new PriceBreakdown(subtotal, promotion.code(), promotion.discountCents(), fee);
    }

    /** Upper-cases and trims what the customer typed. */
    public static List<String> normalise(List<String> enteredCodes) {
        if (enteredCodes == null) {
            return List.of();
        }
        return enteredCodes.stream()
                .filter(c -> c != null && !c.isBlank())
                .map(c -> c.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    /** Unknown and switched-off codes are silently skipped. */
    private List<PromoCode> knownActiveCodes(List<String> enteredCodes) {
        List<PromoCode> found = new ArrayList<>();
        for (String code : normalise(enteredCodes)) {
            promoCodes.findById(code).filter(PromoCode::isActive).ifPresent(found::add);
        }
        return found;
    }
}
