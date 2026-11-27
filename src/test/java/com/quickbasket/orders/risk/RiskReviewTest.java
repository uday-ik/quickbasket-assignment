package com.quickbasket.orders.risk;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.quickbasket.orders.support.ApiTest;

/** New accounts (under 7 days) paying more than $150.00 are held for an ops check. */
class RiskReviewTest extends ApiTest {

    long slot;

    @BeforeEach
    void world() {
        data.standardCatalog();
        slot = data.openSlot();
    }

    @Test
    void aNewAccountPlacingALargeOrderGoesUnderReview() throws Exception {
        long newCustomer = data.customer("New Shopper", Duration.ofDays(2));
        String order = checkout(newCustomer, slot, List.of(), "RIB-EYE", 7); // $153.93

        pay(order, "tok_visa")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"))
                .andExpect(jsonPath("$.paidAt").isNotEmpty())
                .andExpect(jsonPath("$.confirmedAt").isEmpty());
    }

    @Test
    void theLimitsAreStrict() throws Exception {
        long newCustomer = data.customer("New Shopper", Duration.ofDays(2));
        String exactly150 = checkout(newCustomer, slot, List.of(), "BOX-1500", 10);
        pay(exactly150, "tok_visa").andExpect(jsonPath("$.status").value("CONFIRMED"));

        long sevenDaysOld = data.customer("Week Old", Duration.ofDays(7));
        String big = checkout(sevenDaysOld, slot, List.of(), "RIB-EYE", 7);
        pay(big, "tok_visa").andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void establishedAccountsAreNotReviewed() throws Exception {
        String order = checkout(data.establishedCustomer(), slot, List.of(), "RIB-EYE", 20);

        pay(order, "tok_visa").andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void approvingTheReviewConfirmsTheOrder() throws Exception {
        long newCustomer = data.customer("New Shopper", Duration.ofDays(2));
        String order = checkout(newCustomer, slot, List.of(), "RIB-EYE", 7);
        pay(order, "tok_visa");

        clock.advance(Duration.ofHours(3));
        action(order, "review/approve")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.confirmedAt").value("2026-11-02T12:00:00Z"));

        action(order, "review/approve").andExpect(status().isConflict());
    }
}
