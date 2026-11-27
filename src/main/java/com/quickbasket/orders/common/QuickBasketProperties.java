package com.quickbasket.orders.common;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Business settings bound from the {@code quickbasket.*} section of application.yml.
 * Every value here can be changed per environment without touching code.
 */
@ConfigurationProperties(prefix = "quickbasket")
public record QuickBasketProperties(
        Delivery delivery,
        Inventory inventory,
        Payment payment,
        Risk risk,
        Loyalty loyalty) {

    /** quickbasket.delivery.* */
    public record Delivery(long feeCents, long freeThresholdCents, int slotCutoffMinutes, String zone) {
    }

    /** quickbasket.inventory.* */
    public record Inventory(Duration reservationTtl, Duration sweepInterval) {
    }

    /** quickbasket.payment.* */
    public record Payment(int maxAttempts) {
    }

    /** quickbasket.risk.* */
    public record Risk(Duration newAccountAge, long reviewThresholdCents) {
    }

    /** quickbasket.loyalty.* */
    public record Loyalty(int pointsPerDollar) {
    }
}
