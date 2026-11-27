package com.quickbasket.orders.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.quickbasket.orders.support.ApiTest;

class PaymentServiceTest extends ApiTest {

    @Autowired FakePaymentGateway gateway;

    long customer;
    long slot;

    @BeforeEach
    void world() {
        data.standardCatalog();
        customer = data.establishedCustomer();
        slot = data.openSlot();
    }

    @Test
    void aTimeoutIsRetriedWithTheSameKeyAndChargedOnlyOnce() throws Exception {
        String order = checkout(customer, slot, List.of(), "SAL-FIL", 3);

        pay(order, "tok_timeout").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONFIRMED"));

        String key = "pay-" + order;
        assertThat(gateway.attemptsFor(key)).isEqualTo(2);
        assertThat(gateway.capturesFor(key)).isEqualTo(1);
    }

    @Test
    void aDeclinedCardReturns402AndTheOrderStaysPending() throws Exception {
        String order = checkout(customer, slot, List.of(), "AVO-HASS", 2);

        pay(order, "tok_decline").andExpect(status().isPaymentRequired());

        assertThat(gateway.attemptsFor("pay-" + order)).isEqualTo(1);
        getJson("/api/orders/" + order).andExpect(jsonPath("$.status").value("PENDING_PAYMENT"));
        getJson("/api/products/AVO-HASS/availability").andExpect(jsonPath("$.reserved").value(2));

        pay(order, "tok_visa").andExpect(jsonPath("$.status").value("CONFIRMED")); // another card works
    }

    @Test
    void aGatewayOutageGivesUpAfterThreeAttempts() throws Exception {
        String order = checkout(customer, slot, List.of(), "SAL-FIL", 3);

        pay(order, "tok_gateway_down").andExpect(status().isServiceUnavailable());

        assertThat(gateway.attemptsFor("pay-" + order)).isEqualTo(3);
        assertThat(gateway.capturesFor("pay-" + order)).isZero();
        getJson("/api/orders/" + order).andExpect(jsonPath("$.status").value("PENDING_PAYMENT"));
    }

    @Test
    void theGatewayNeverChargesTheSameKeyTwice() {
        FakePaymentGateway fresh = new FakePaymentGateway();
        PaymentGateway.ChargeRequest request = new PaymentGateway.ChargeRequest("pay-QB-1", 2500, "tok_visa");

        PaymentGateway.ChargeResult first = fresh.charge(request);
        PaymentGateway.ChargeResult second = fresh.charge(request);

        assertThat(second.chargeId()).isEqualTo(first.chargeId());
        assertThat(fresh.capturesFor("pay-QB-1")).isEqualTo(1);
    }
}
