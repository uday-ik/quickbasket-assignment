package com.quickbasket.orders.support;

import java.time.Duration;

import com.quickbasket.orders.common.QuickBasketProperties;

/** The same settings as application.yml, for plain unit tests that don't start Spring. */
public final class TestSettings {

    private TestSettings() {
    }

    public static QuickBasketProperties defaults() {
        return new QuickBasketProperties(
                new QuickBasketProperties.Delivery(499, 3500, 90, "UTC"),
                new QuickBasketProperties.Inventory(Duration.ofMinutes(15), Duration.ofSeconds(60)),
                new QuickBasketProperties.Payment(3),
                new QuickBasketProperties.Risk(Duration.ofDays(7), 15000),
                new QuickBasketProperties.Loyalty(1));
    }
}
