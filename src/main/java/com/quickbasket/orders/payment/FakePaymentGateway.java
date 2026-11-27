package com.quickbasket.orders.payment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

/**
 * In-memory stand-in for the card processor. Deterministic, driven by the card token:
 *
 * <ul>
 *   <li>{@code tok_decline}      - always declined</li>
 *   <li>{@code tok_timeout}      - the first attempt takes the money but the answer is lost (timeout);
 *                                  later attempts with the same idempotency key get that charge back</li>
 *   <li>{@code tok_gateway_down} - every attempt times out, nothing is charged</li>
 *   <li>anything else           - approved</li>
 * </ul>
 *
 * Like a real processor, it remembers approved charges by idempotency key.
 */
@Component
public class FakePaymentGateway implements PaymentGateway {

    private final Map<String, ChargeResult> chargesByKey = new ConcurrentHashMap<>();
    private final Map<String, Integer> attemptsByKey = new ConcurrentHashMap<>();
    private final List<String> capturedKeys = new ArrayList<>();
    private final List<String> refunds = new ArrayList<>();
    private final AtomicInteger sequence = new AtomicInteger(5000);

    @Override
    public synchronized ChargeResult charge(ChargeRequest request) {
        String key = request.idempotencyKey();
        int attempt = attemptsByKey.merge(key, 1, Integer::sum);

        ChargeResult earlier = chargesByKey.get(key);
        if (earlier != null) {
            return earlier;
        }

        switch (request.cardToken()) {
            case "tok_decline":
                return new ChargeResult(null, false, "card_declined");
            case "tok_gateway_down":
                throw new GatewayTimeoutException("Payment provider timed out (attempt " + attempt + ")");
            case "tok_timeout":
                capture(key);
                throw new GatewayTimeoutException("Payment provider timed out (attempt " + attempt + ")");
            default:
                return capture(key);
        }
    }

    @Override
    public synchronized String refund(String chargeId, long amountCents) {
        String refundId = "re_" + sequence.incrementAndGet();
        refunds.add(refundId + ":" + chargeId + ":" + amountCents);
        return refundId;
    }

    private ChargeResult capture(String key) {
        ChargeResult result = new ChargeResult("ch_" + sequence.incrementAndGet(), true, "approved");
        chargesByKey.put(key, result);
        capturedKeys.add(key);
        return result;
    }

    /** How many times money was actually taken for this key. */
    public synchronized long capturesFor(String idempotencyKey) {
        return capturedKeys.stream().filter(idempotencyKey::equals).count();
    }

    /** How many charge calls arrived with this key. */
    public synchronized int attemptsFor(String idempotencyKey) {
        return attemptsByKey.getOrDefault(idempotencyKey, 0);
    }
}
