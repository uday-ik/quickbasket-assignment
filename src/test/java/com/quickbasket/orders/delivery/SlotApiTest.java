package com.quickbasket.orders.delivery;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.quickbasket.orders.support.ApiTest;

/** The clock starts at 09:00 UTC on 2026-11-02. Slots close 90 minutes before they start. */
class SlotApiTest extends ApiTest {

    long customer;

    @BeforeEach
    void world() {
        data.standardCatalog();
        customer = data.establishedCustomer();
    }

    @Test
    void listsOnlyBookableSlotsForTheRequestedDate() throws Exception {
        data.slotStartingIn(Duration.ofHours(3), 10);     // today 12:00 - bookable
        data.slotStartingIn(Duration.ofHours(27), 10);    // tomorrow 12:00 - different date
        data.slotStartingIn(Duration.ofMinutes(60), 10);  // today 10:00 - inside the cutoff
        data.slotStartingIn(Duration.ofHours(5), 0);      // today 14:00 - no capacity

        getJson("/api/slots?date=2026-11-02")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].startsAt").value("2026-11-02T12:00:00Z"))
                .andExpect(jsonPath("$[0].bookingClosesAt").value("2026-11-02T10:30:00Z"));
    }

    @Test
    void aSlotClosesNinetyMinutesBeforeItStarts() throws Exception {
        long closingSoon = data.slotStartingIn(Duration.ofMinutes(91), 10);
        checkout(customer, closingSoon, List.of(), "EGG-12", 1);

        clock.advance(Duration.ofMinutes(1));   // now exactly 90 minutes before the start

        checkoutRequest(customer, closingSoon, List.of(), "EGG-12", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details[0]").value(org.hamcrest.Matchers.containsString("closed for booking")));
    }

    @Test
    void aFullSlotCannotBeBooked() throws Exception {
        long tiny = data.slotStartingIn(Duration.ofHours(4), 1);
        checkout(customer, tiny, List.of(), "EGG-12", 1);

        checkoutRequest(customer, tiny, List.of(), "EGG-12", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details[0]").value("Slot " + tiny + " is full"));
    }
}
