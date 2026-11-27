package com.quickbasket.orders.refund;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.quickbasket.orders.order.Order;
import com.quickbasket.orders.order.OrderLine;
import com.quickbasket.orders.pricing.PriceBreakdown;
import com.quickbasket.orders.support.TestClockConfig;

class RefundCalculatorTest {

    private final RefundCalculator calculator = new RefundCalculator();

    /** $60.00 of salmon, FRESH15 applied, free delivery: the customer paid $51.00. */
    private static Order sixtyDollarOrder() {
        return new Order(1L, 1L, List.of(new OrderLine("SAL-FIL", "Salmon", 1500, 4)),
                new PriceBreakdown(6000, "FRESH15", 900, 0), List.of("FRESH15"), TestClockConfig.START);
    }

    @Test
    void unpaidOrdersGetNothingBack() {
        assertThat(calculator.refundFor(sixtyDollarOrder())).isZero();
    }

    @Test
    void aPaidOrderIsRefundedWhatTheCustomerPaid() {
        Order order = sixtyDollarOrder();
        order.markPaid("ch_1", TestClockConfig.START);

        assertThat(calculator.refundFor(order)).isEqualTo(5100);
    }
}
