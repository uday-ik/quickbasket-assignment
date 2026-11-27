package com.quickbasket.orders.order;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.quickbasket.orders.support.ApiTest;

class OrderLifecycleApiTest extends ApiTest {

    long customer;
    long slot;

    @BeforeEach
    void world() {
        data.standardCatalog();
        customer = data.establishedCustomer();
        slot = data.openSlot();
    }

    @Test
    void aPaidOrderGoesThroughFulfilment() throws Exception {
        String order = checkout(customer, slot, List.of(), "SAL-FIL", 3);

        pay(order, "tok_visa").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"));
        action(order, "pack").andExpect(jsonPath("$.status").value("PACKED"));
        action(order, "dispatch").andExpect(jsonPath("$.status").value("OUT_FOR_DELIVERY"));
        action(order, "deliver").andExpect(jsonPath("$.status").value("DELIVERED"));
    }

    @Test
    void illegalMovesReturn409() throws Exception {
        String order = checkout(customer, slot, List.of(), "SAL-FIL", 3);

        action(order, "deliver")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details[0]").value("Order " + order + " cannot move from PENDING_PAYMENT to DELIVERED"));

        pay(order, "tok_visa");
        action(order, "dispatch").andExpect(status().isConflict());
        pay(order, "tok_visa").andExpect(status().isConflict());
    }

    @Test
    void cancellingAnUnpaidOrderReleasesStockAndSlot() throws Exception {
        long smallSlot = data.slotStartingIn(java.time.Duration.ofHours(4), 1);
        String order = checkout(customer, smallSlot, List.of(), "AVO-HASS", 4);

        action(order, "cancel")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.refundCents").value(0));

        getJson("/api/products/AVO-HASS/availability").andExpect(jsonPath("$.available").value(10));
        checkout(customer, smallSlot, List.of(), "EGG-12", 1); // the slot has room again
    }

    @Test
    void packedOrdersCannotBeCancelled() throws Exception {
        String order = checkout(customer, slot, List.of(), "SAL-FIL", 3);
        pay(order, "tok_visa");
        action(order, "pack");

        action(order, "cancel")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details[0]").value("Order " + order + " cannot move from PACKED to CANCELLED"));
    }

    @Test
    void cancellingAPaidOrderRestocksAndTakesBackItsPoints() throws Exception {
        String order = checkout(customer, slot, List.of(), "SAL-FIL", 3);
        pay(order, "tok_visa");
        getJson("/api/customers/" + customer + "/loyalty").andExpect(jsonPath("$.pointsBalance").value(48));

        action(order, "cancel").andExpect(jsonPath("$.status").value("CANCELLED"));

        getJson("/api/products/SAL-FIL/availability").andExpect(jsonPath("$.onHand").value(50));
        getJson("/api/customers/" + customer + "/loyalty")
                .andExpect(jsonPath("$.pointsBalance").value(0))
                .andExpect(jsonPath("$.entries.length()").value(2));
    }
}
