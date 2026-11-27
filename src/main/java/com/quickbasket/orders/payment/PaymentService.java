package com.quickbasket.orders.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.quickbasket.orders.common.QuickBasketProperties;
import com.quickbasket.orders.order.Order;

/**
 * Talks to the payment gateway on behalf of an order.
 *
 * Timeouts are retried up to quickbasket.payment.max-attempts times in total. Every attempt for
 * the same order carries the same idempotency key, so the gateway treats them as one payment.
 */
@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentGateway gateway;
    private final int maxAttempts;

    public PaymentService(PaymentGateway gateway, QuickBasketProperties properties) {
        this.gateway = gateway;
        this.maxAttempts = properties.payment().maxAttempts();
    }

    public static String idempotencyKeyFor(Order order) {
        return "pay-" + order.getNumber();
    }

    /**
     * Charges the order total to the card.
     *
     * @return the gateway's charge id
     * @throws PaymentDeclinedException if the card is refused (not retried)
     * @throws GatewayTimeoutException  if every attempt timed out
     */
    public String charge(Order order, String cardToken) {
        PaymentGateway.ChargeRequest request = new PaymentGateway.ChargeRequest(
                idempotencyKeyFor(order), order.getPricing().getTotalCents(), cardToken);

        GatewayTimeoutException lastTimeout = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                PaymentGateway.ChargeResult result = gateway.charge(request);
                if (!result.approved()) {
                    throw new PaymentDeclinedException(order.getNumber(), result.message());
                }
                return result.chargeId();
            } catch (GatewayTimeoutException e) {
                lastTimeout = e;
                log.warn("Payment attempt {}/{} for {} timed out", attempt, maxAttempts, order.getNumber());
            }
        }
        throw lastTimeout;
    }

    public String refund(Order order, long amountCents) {
        return gateway.refund(order.getPaymentReference(), amountCents);
    }
}
