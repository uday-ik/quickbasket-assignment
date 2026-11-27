package com.quickbasket.orders.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** How many units of a product are physically in the store right now. */
@Entity
public class StockItem {

    @Id
    private String sku;

    @Column(nullable = false)
    private int onHand;

    protected StockItem() {
        // required by JPA
    }

    public StockItem(String sku, int onHand) {
        this.sku = sku;
        this.onHand = onHand;
    }

    /** Units leave the shelf (an order was paid for). */
    public void deduct(int quantity) {
        this.onHand -= quantity;
    }

    /** Units go back on the shelf (a paid order was cancelled before packing). */
    public void restock(int quantity) {
        this.onHand += quantity;
    }

    public String getSku() {
        return sku;
    }

    public int getOnHand() {
        return onHand;
    }
}
