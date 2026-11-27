package com.quickbasket.orders.catalog;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.quickbasket.orders.support.ApiTest;

/** Products and customers: the read-only reference data. */
class CatalogApiTest extends ApiTest {

    @Test
    void productsAndTheirAvailabilityCanBeRead() throws Exception {
        data.standardCatalog();

        getJson("/api/products").andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8));
        getJson("/api/products/AVO-HASS/availability")
                .andExpect(jsonPath("$.onHand").value(10))
                .andExpect(jsonPath("$.available").value(10));
        getJson("/api/products/NOPE/availability").andExpect(status().isNotFound());
    }

    @Test
    void customersCanBeReadAndUnknownOnesAre404() throws Exception {
        long id = data.customer("Maya Chen", Duration.ofDays(30));

        getJson("/api/customers/" + id)
                .andExpect(jsonPath("$.name").value("Maya Chen"))
                .andExpect(jsonPath("$.createdAt").value("2026-10-03T09:00:00Z"));
        getJson("/api/customers/999999").andExpect(status().isNotFound());
        getJson("/api/customers/999999/loyalty").andExpect(status().isNotFound());
    }
}
