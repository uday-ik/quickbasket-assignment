package com.quickbasket.orders.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.quickbasket.orders.support.ApiTest;

/** Reservations expire after quickbasket.inventory.reservation-ttl (15 minutes); the sweeper cleans them up. */
class ReservationSweeperTest extends ApiTest {

    @Autowired ReservationSweeper sweeper;

    long customer;
    long slot;

    @BeforeEach
    void world() {
        data.standardCatalog();
        customer = data.establishedCustomer();
        slot = data.openSlot();
    }

    @Test
    void aReservationHoldsStockUntilItExpires() throws Exception {
        checkout(customer, slot, List.of(), "AVO-HASS", 3);

        clock.advance(Duration.ofMinutes(14));
        assertThat(sweeper.sweep()).isZero();

        getJson("/api/products/AVO-HASS/availability")
                .andExpect(jsonPath("$.reserved").value(3))
                .andExpect(jsonPath("$.available").value(7));
    }

    @Test
    void theSweeperReleasesExpiredReservationsAndCancelsTheUnpaidOrder() throws Exception {
        String order = checkout(customer, slot, List.of(), "AVO-HASS", 3);

        clock.advance(Duration.ofMinutes(15));
        assertThat(sweeper.sweep()).isEqualTo(1);

        getJson("/api/products/AVO-HASS/availability").andExpect(jsonPath("$.available").value(10));
        getJson("/api/orders/" + order)
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancellationReason").value("Payment not received in time"));
    }

    @Test
    void expiredStockOnlyComesBackWhenTheSweeperRuns() throws Exception {
        checkout(customer, slot, List.of(), "AVO-HASS", 3);

        clock.advance(Duration.ofMinutes(20));
        getJson("/api/products/AVO-HASS/availability").andExpect(jsonPath("$.reserved").value(3));

        sweeper.sweep();
        getJson("/api/products/AVO-HASS/availability").andExpect(jsonPath("$.reserved").value(0));
    }

    @Test
    void payingTurnsTheReservationIntoARealDeduction() throws Exception {
        String order = checkout(customer, slot, List.of(), "AVO-HASS", 2, "SAL-FIL", 2);
        pay(order, "tok_visa");

        getJson("/api/products/AVO-HASS/availability")
                .andExpect(jsonPath("$.onHand").value(8))
                .andExpect(jsonPath("$.reserved").value(0));

        clock.advance(Duration.ofMinutes(30));
        assertThat(sweeper.sweep()).isZero();
        getJson("/api/orders/" + order).andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
