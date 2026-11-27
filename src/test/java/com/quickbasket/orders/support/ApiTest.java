package com.quickbasket.orders.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

/**
 * Base class for tests that drive the real application through its HTTP API (MockMvc).
 *
 * Not @Transactional on purpose: each request commits like it does in production,
 * so after-commit listeners (loyalty points) really run.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestClockConfig.class, TestData.class})
public abstract class ApiTest {

    @Autowired protected MockMvc mvc;
    @Autowired protected MutableClock clock;
    @Autowired protected TestData data;

    /** The clock and database are shared by every test in the run, so put them back each time. */
    @BeforeEach
    void resetWorld() {
        clock.setInstant(TestClockConfig.START);
        data.reset();
    }

    /** Checks out and returns the new order number. {@code skuAndQuantity} is "SKU", qty, "SKU", qty... */
    protected String checkout(long customerId, long slotId, List<String> promoCodes, Object... skuAndQuantity)
            throws Exception {
        String body = checkoutRequest(customerId, slotId, promoCodes, skuAndQuantity)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    protected ResultActions checkoutRequest(long customerId, long slotId, List<String> promoCodes,
                                            Object... skuAndQuantity) throws Exception {
        StringBuilder lines = new StringBuilder();
        for (int i = 0; i < skuAndQuantity.length; i += 2) {
            if (i > 0) {
                lines.append(',');
            }
            lines.append("{\"sku\":\"").append(skuAndQuantity[i]).append("\",\"quantity\":").append(skuAndQuantity[i + 1]).append('}');
        }
        String codes = promoCodes.stream().map(c -> "\"" + c + "\"").collect(Collectors.joining(",", "[", "]"));
        String body = "{\"customerId\":" + customerId + ",\"slotId\":" + slotId
                + ",\"promoCodes\":" + codes + ",\"lines\":[" + lines + "]}";
        return mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    protected ResultActions pay(String orderNumber, String cardToken) throws Exception {
        return mvc.perform(post("/api/orders/" + orderNumber + "/pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"cardToken\":\"" + cardToken + "\"}"));
    }

    /** POST /api/orders/{n}/{action}, e.g. action("QB-1001", "pack"). */
    protected ResultActions action(String orderNumber, String action) throws Exception {
        return mvc.perform(post("/api/orders/" + orderNumber + "/" + action));
    }

    protected ResultActions getJson(String path) throws Exception {
        return mvc.perform(get(path));
    }
}
