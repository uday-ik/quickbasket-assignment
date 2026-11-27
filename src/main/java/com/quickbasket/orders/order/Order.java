package com.quickbasket.orders.order;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import com.quickbasket.orders.pricing.PriceBreakdown;

/**
 * A customer's order. Persisted to the ORDERS table.
 *
 * The numeric id comes from a sequence starting at 1001; customers and ops see it
 * as an order number like "QB-1001" (see {@link #getNumber()}).
 * The status only changes through {@link OrderStateMachine}.
 */
@Entity
@Table(name = "orders")
@SequenceGenerator(name = "order_number_seq", sequenceName = "order_number_seq", initialValue = 1001, allocationSize = 1)
public class Order {

    public static final String NUMBER_PREFIX = "QB-";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "order_number_seq")
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long slotId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING_PAYMENT;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_lines", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "line_no")
    private List<OrderLine> lines = new ArrayList<>();

    /** Prices are worked out once at checkout and frozen here. */
    @Embedded
    private PriceBreakdown pricing;

    /** The promo codes as the customer entered them, comma-separated (may be empty). */
    @Column(nullable = false)
    private String promoCodesEntered = "";

    @Column(nullable = false)
    private Instant createdAt;

    private Instant paidAt;
    private Instant confirmedAt;
    private Instant cancelledAt;

    /** The payment gateway's charge id, set once payment succeeds. */
    private String paymentReference;

    /** Set when the order is cancelled; 0 if nothing was charged. */
    private Long refundCents;

    private String cancellationReason;

    protected Order() {
        // required by JPA
    }

    public Order(Long customerId, Long slotId, List<OrderLine> lines, PriceBreakdown pricing,
                 List<String> promoCodesEntered, Instant createdAt) {
        this.customerId = customerId;
        this.slotId = slotId;
        this.lines = new ArrayList<>(lines);
        this.pricing = pricing;
        this.promoCodesEntered = String.join(",", promoCodesEntered);
        this.createdAt = createdAt;
    }

    /** "QB-1001" for id 1001. */
    public String getNumber() {
        return NUMBER_PREFIX + id;
    }

    /** Turns "QB-1001" back into 1001. Anything that is not a valid order number gives empty. */
    public static Optional<Long> idFromNumber(String number) {
        if (number == null || !number.startsWith(NUMBER_PREFIX)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(number.substring(NUMBER_PREFIX.length())));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /** Only OrderStateMachine calls this, after checking the move is allowed. */
    void changeStatus(OrderStatus next, Instant at) {
        this.status = next;
        switch (next) {
            case CONFIRMED -> this.confirmedAt = at;
            case CANCELLED -> this.cancelledAt = at;
            default -> { }
        }
    }

    public void markPaid(String paymentReference, Instant at) {
        this.paymentReference = paymentReference;
        this.paidAt = at;
    }

    public void recordCancellation(String reason, long refundCents) {
        this.cancellationReason = reason;
        this.refundCents = refundCents;
    }

    public boolean isPaid() {
        return paidAt != null;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getSlotId() {
        return slotId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderLine> getLines() {
        return List.copyOf(lines);
    }

    public PriceBreakdown getPricing() {
        return pricing;
    }

    public List<String> getPromoCodesEntered() {
        return promoCodesEntered.isEmpty() ? List.of() : Arrays.asList(promoCodesEntered.split(","));
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public Long getRefundCents() {
        return refundCents;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }
}
