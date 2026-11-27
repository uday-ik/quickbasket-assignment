package com.quickbasket.orders.payment;

/**
 * The card processor, seen from our side. The only implementation in this repo is
 * FakePaymentGateway; production swaps in the real processor's client.
 *
 * Gateways treat the idempotency key as "the same payment": sending a key that was
 * already charged returns the original charge instead of taking the money again.
 */
public interface PaymentGateway {

    record ChargeRequest(String idempotencyKey, long amountCents, String cardToken) {
    }

    /** approved=false means the card was declined; chargeId is then null. */
    record ChargeResult(String chargeId, boolean approved, String message) {
    }

    /** @throws GatewayTimeoutException if the processor did not answer in time */
    ChargeResult charge(ChargeRequest request);

    /** Sends money back against an earlier charge. Returns the refund id. */
    String refund(String chargeId, long amountCents);
}
