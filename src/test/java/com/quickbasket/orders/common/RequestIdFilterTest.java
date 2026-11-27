package com.quickbasket.orders.common;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import org.junit.jupiter.api.Test;

import com.quickbasket.orders.support.ApiTest;

class RequestIdFilterTest extends ApiTest {

    @Test
    void everyResponseCarriesARequestId() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(header().exists(RequestIdFilter.HEADER));

        mvc.perform(get("/api/orders/QB-1").header(RequestIdFilter.HEADER, "trace-abc-123"))
                .andExpect(header().string(RequestIdFilter.HEADER, "trace-abc-123"));
    }
}
