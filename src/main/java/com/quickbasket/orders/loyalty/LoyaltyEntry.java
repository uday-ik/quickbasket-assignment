package com.quickbasket.orders.loyalty;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** One line in a customer's points ledger: points earned (positive) or taken back (negative). */
@Entity
public class LoyaltyEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private String orderNumber;

    @Column(nullable = false)
    private long points;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Instant recordedAt;

    protected LoyaltyEntry() {
        // required by JPA
    }

    public LoyaltyEntry(Long customerId, String orderNumber, long points, String description, Instant recordedAt) {
        this.customerId = customerId;
        this.orderNumber = orderNumber;
        this.points = points;
        this.description = description;
        this.recordedAt = recordedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public long getPoints() {
        return points;
    }

    public String getDescription() {
        return description;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
