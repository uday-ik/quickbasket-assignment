package com.quickbasket.orders.loyalty;

import java.time.Instant;
import java.util.List;

/** What GET /api/customers/{id}/loyalty returns. */
public record LoyaltyStatement(Long customerId, long pointsBalance, List<Entry> entries) {

    public record Entry(String orderId, long points, String description, Instant recordedAt) {

        static Entry from(LoyaltyEntry entry) {
            return new Entry(entry.getOrderNumber(), entry.getPoints(), entry.getDescription(), entry.getRecordedAt());
        }
    }
}
