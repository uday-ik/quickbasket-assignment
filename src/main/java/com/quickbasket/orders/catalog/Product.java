package com.quickbasket.orders.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Something we sell. Prices are in US cents. Stock levels live in inventory.StockItem. */
@Entity
public class Product {

    @Id
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private long priceCents;

    /** e.g. PRODUCE, DAIRY, BAKERY, PANTRY, MEAT, BEVERAGES, HOUSEHOLD. */
    @Column(nullable = false)
    private String category;

    protected Product() {
        // required by JPA
    }

    public Product(String sku, String name, long priceCents, String category) {
        this.sku = sku;
        this.name = name;
        this.priceCents = priceCents;
        this.category = category;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public String getCategory() {
        return category;
    }
}
