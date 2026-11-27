package com.quickbasket.orders.risk;

import java.time.Clock;
import java.time.Duration;

import org.springframework.stereotype.Service;

import com.quickbasket.orders.common.QuickBasketProperties;
import com.quickbasket.orders.customer.Customer;
import com.quickbasket.orders.order.Order;

/**
 * Fraud screening, run once when a payment succeeds.
 * Thresholds come from quickbasket.risk.* in application.yml.
 */
@Service
public class RiskService {

    private final QuickBasketProperties.Risk settings;
    private final Clock clock;

    public RiskService(QuickBasketProperties properties, Clock clock) {
        this.settings = properties.risk();
        this.clock = clock;
    }

    /** True when a new account places a large order; such orders go to UNDER_REVIEW instead of CONFIRMED. */
    public boolean requiresReview(Customer customer, Order order) {
        Duration accountAge = Duration.between(customer.getCreatedAt(), clock.instant());
        boolean newAccount = accountAge.compareTo(settings.newAccountAge()) < 0;
        boolean largeOrder = order.getPricing().getTotalCents() > settings.reviewThresholdCents();
        return newAccount && largeOrder;
    }
}
