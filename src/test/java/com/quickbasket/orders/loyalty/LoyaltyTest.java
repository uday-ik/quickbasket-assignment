package com.quickbasket.orders.loyalty;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.quickbasket.orders.support.ApiTest;

/**
 * Points are written by an after-commit listener, so these tests go through the HTTP API
 * (each request commits) rather than calling services inside one test transaction.
 */
class LoyaltyTest extends ApiTest {

    long slot;

    @BeforeEach
    void world() {
        data.standardCatalog();
        slot = data.openSlot();
    }

    @Test
    void pointsAreEarnedPerWholeDollarOfGroceriesNotDelivery() throws Exception {
        long customer = data.establishedCustomer();
        // $33.99 of groceries + $4.99 delivery
        String order = checkout(customer, slot, List.of(), "SAL-FIL", 1, "BRD-SOUR", 1, "EGG-12", 1, "STR-1LB", 1, "BAN-BUNCH", 1);
        getJson("/api/customers/" + customer + "/loyalty").andExpect(jsonPath("$.pointsBalance").value(0));

        pay(order, "tok_visa");

        getJson("/api/customers/" + customer + "/loyalty")
                .andExpect(jsonPath("$.pointsBalance").value(33))
                .andExpect(jsonPath("$.entries[0].orderId").value(order));
    }

    @Test
    void ordersUnderReviewEarnPointsOnlyOnceApproved() throws Exception {
        long newCustomer = data.customer("New Shopper", Duration.ofDays(1));
        String order = checkout(newCustomer, slot, List.of("FRESH15"), "RIB-EYE", 9); // $197.91 - 15%

        pay(order, "tok_visa").andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
        getJson("/api/customers/" + newCustomer + "/loyalty").andExpect(jsonPath("$.pointsBalance").value(0));

        action(order, "review/approve");
        getJson("/api/customers/" + newCustomer + "/loyalty").andExpect(jsonPath("$.pointsBalance").value(168));
    }
}
