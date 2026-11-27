package com.quickbasket.orders.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.quickbasket.orders.order.OrderLine;

/** Plain unit test: the three promotion strategies and the engine that chooses between them. */
class PromotionEngineTest {

    private final PromotionEngine engine = new PromotionEngine(
            List.of(new PercentOffPromotion(), new FlatOffPromotion(), new BuyXGetYPromotion()));

    private static final PromoCode FRESH15 = PromoCode.percentOff("FRESH15", 15, "15% off");
    private static final PromoCode SAVE5 = PromoCode.flatOff("SAVE5", 500, 3000, "$5 off $30+");
    private static final PromoCode BOGO = PromoCode.buyXGetY("BOGO-AVOCADO", "AVO-HASS", 1, 1, "BOGO");

    private static List<OrderLine> basketWorth(long cents) {
        return List.of(new OrderLine("MIX", "Mixed groceries", cents, 1));
    }

    @Test
    void percentOffRoundsDownToTheCent() {
        // 15% of $33.33 is $4.9995
        PromotionEngine.Applied applied = engine.best(List.of(FRESH15), basketWorth(3333), 3333);

        assertThat(applied.discountCents()).isEqualTo(499);
    }

    @Test
    void flatOffNeedsTheMinimumSubtotal() {
        assertThat(engine.best(List.of(SAVE5), basketWorth(2999), 2999)).isEqualTo(PromotionEngine.Applied.NONE);
        assertThat(engine.best(List.of(SAVE5), basketWorth(3000), 3000).discountCents()).isEqualTo(500);
    }

    @Test
    void buyOneGetOneFreeMakesEveryOtherUnitFree() {
        List<OrderLine> threeAvocados = List.of(new OrderLine("AVO-HASS", "Hass avocado", 199, 3));
        List<OrderLine> fourAvocados = List.of(new OrderLine("AVO-HASS", "Hass avocado", 199, 4));

        assertThat(engine.best(List.of(BOGO), threeAvocados, 597).discountCents()).isEqualTo(199);
        assertThat(engine.best(List.of(BOGO), fourAvocados, 796).discountCents()).isEqualTo(398);
    }

    @Test
    void onlyTheSingleBestCodeIsApplied() {
        // SAVE5 would give $5.00 and FRESH15 $9.00 on a $60 basket: the customer gets $9.00, not $14.00
        PromotionEngine.Applied applied = engine.best(List.of(SAVE5, FRESH15), basketWorth(6000), 6000);

        assertThat(applied.code()).isEqualTo("FRESH15");
        assertThat(applied.discountCents()).isEqualTo(900);
    }
}
