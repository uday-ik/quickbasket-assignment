package com.quickbasket.orders.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.quickbasket.orders.support.TestSettings;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator(TestSettings.defaults());

    @Test
    void feeIsChargedJustBelowTheThreshold() {
        assertThat(calculator.feeFor(3499)).isEqualTo(499);
    }

    @Test
    void deliveryIsFreeFromTheThresholdUp() {
        assertThat(calculator.feeFor(3500)).isZero();
        assertThat(calculator.feeFor(12000)).isZero();
    }
}
