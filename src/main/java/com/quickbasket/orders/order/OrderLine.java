package com.quickbasket.orders.order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * One product in an order. The name and unit price are copied from the catalog at checkout,
 * so later price changes do not alter orders that were already placed.
 */
@Embeddable
public class OrderLine {

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private long unitPriceCents;

    @Column(nullable = false)
    private int quantity;

    protected OrderLine() {
        // required by JPA
    }

    public OrderLine(String sku, String productName, long unitPriceCents, int quantity) {
        this.sku = sku;
        this.productName = productName;
        this.unitPriceCents = unitPriceCents;
        this.quantity = quantity;
    }

    public long lineTotalCents() {
        return unitPriceCents * quantity;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public long getUnitPriceCents() {
        return unitPriceCents;
    }

    public int getQuantity() {
        return quantity;
    }
}
