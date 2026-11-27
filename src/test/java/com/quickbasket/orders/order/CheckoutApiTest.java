package com.quickbasket.orders.order;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.quickbasket.orders.support.ApiTest;

class CheckoutApiTest extends ApiTest {

    long customer;
    long slot;

    @BeforeEach
    void world() {
        data.standardCatalog();
        customer = data.establishedCustomer();
        slot = data.openSlot();
    }

    @Test
    void checkoutCreatesAPendingOrderWithAReadableNumber() throws Exception {
        checkoutRequest(customer, slot, List.of(), "EGG-12", 2, "BRD-SOUR", 1)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/api/orders/QB-\\d+")))
                .andExpect(jsonPath("$.id").value(matchesPattern("QB-\\d+")))
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.lines.length()").value(2))
                .andExpect(jsonPath("$.totalCents").value(1750 + 499));
    }

    @Test
    void checkoutReservesTheStock() throws Exception {
        checkout(customer, slot, List.of(), "AVO-HASS", 2);

        getJson("/api/products/AVO-HASS/availability")
                .andExpect(jsonPath("$.onHand").value(10))
                .andExpect(jsonPath("$.reserved").value(2))
                .andExpect(jsonPath("$.available").value(8));
    }

    @Test
    void checkoutFailsWith409WhenNotEnoughIsAvailable() throws Exception {
        checkout(customer, slot, List.of(), "AVO-HASS", 9);

        checkoutRequest(customer, slot, List.of(), "AVO-HASS", 2)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details[0]").value("Not enough AVO-HASS available: requested 2, available 1"));
    }

    @Test
    void checkoutRejectsAnEmptyBasket() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\": " + customer + ", \"slotId\": " + slot + ", \"lines\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("lines: must not be empty"));
    }

    @Test
    void priceBreakdownShowsWhatWasEnteredAndWhatWasApplied() throws Exception {
        String order = checkout(customer, slot, List.of("save5", "FRESH15"), "SAL-FIL", 3, "EGG-12", 2, "BRD-SOUR", 1);

        getJson("/api/orders/" + order + "/price-breakdown")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotalCents").value(6550))
                .andExpect(jsonPath("$.promoCodesEntered[0]").value("SAVE5"))
                .andExpect(jsonPath("$.promoCodesEntered[1]").value("FRESH15"))
                .andExpect(jsonPath("$.appliedPromoCode").value("FRESH15"))
                .andExpect(jsonPath("$.discountCents").value(982))
                .andExpect(jsonPath("$.deliveryFeeCents").value(0))
                .andExpect(jsonPath("$.totalCents").value(5568));
    }

    @Test
    void unknownThingsReturn404() throws Exception {
        getJson("/api/orders/QB-999999").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.details[0]").value("Order QB-999999 not found"));
        getJson("/api/orders/banana").andExpect(status().isNotFound());
        checkoutRequest(999_999, slot, List.of(), "EGG-12", 1).andExpect(status().isNotFound());
        checkoutRequest(customer, slot, List.of(), "NO-SUCH-SKU", 1).andExpect(status().isNotFound());
    }
}
