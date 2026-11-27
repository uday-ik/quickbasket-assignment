package com.quickbasket.orders.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.quickbasket.orders.order.OrderLine;
import com.quickbasket.orders.support.ApiTest;

class PricingServiceTest extends ApiTest {

    @Autowired PricingService pricing;

    @BeforeEach
    void catalog() {
        data.standardCatalog();
    }

    private static final List<OrderLine> FORTY_DOLLARS = List.of(
            new OrderLine("SAL-FIL", "Salmon", 1600, 1),
            new OrderLine("BRD-SOUR", "Sourdough", 650, 2),
            new OrderLine("EGG-12", "Eggs", 550, 2));

    @Test
    void freeDeliveryThresholdIsCheckedAfterTheDiscount() {
        PriceBreakdown price = pricing.price(FORTY_DOLLARS, List.of("FRESH15"));

        assertThat(price.getSubtotalCents()).isEqualTo(4000);
        assertThat(price.getDiscountCents()).isEqualTo(600);
        assertThat(price.getDeliveryFeeCents()).isEqualTo(499);
        assertThat(price.getTotalCents()).isEqualTo(3899);
    }

    @Test
    void unknownAndRetiredCodesAreIgnored() {
        PriceBreakdown price = pricing.price(FORTY_DOLLARS, List.of("NOT-A-CODE", "spring10"));

        assertThat(price.getAppliedPromoCode()).isNull();
        assertThat(price.getDiscountCents()).isZero();
        assertThat(price.getTotalCents()).isEqualTo(4000);
    }
}
