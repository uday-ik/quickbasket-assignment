package com.quickbasket.orders.pricing;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

/**
 * A promo code marketing has set up, e.g. FRESH15. Its {@link Type} decides which
 * {@link Promotion} strategy works out the discount; the other fields are that strategy's settings.
 */
@Entity
public class PromoCode {

    public enum Type { PERCENT_OFF, FLAT_OFF, BUY_X_GET_Y }

    @Id
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Column(nullable = false)
    private String description;

    /** The basket subtotal needed before the code does anything (0 = no minimum). */
    @Column(nullable = false)
    private long minSubtotalCents;

    /** PERCENT_OFF only. */
    private Integer percentOff;

    /** FLAT_OFF only. */
    private Long amountOffCents;

    /** BUY_X_GET_Y only: which product, how many to buy, how many then come free. */
    private String sku;
    private Integer buyQuantity;
    private Integer freeQuantity;

    @Column(nullable = false)
    private boolean active = true;

    protected PromoCode() {
        // required by JPA
    }

    private PromoCode(String code, Type type, String description, long minSubtotalCents) {
        this.code = code;
        this.type = type;
        this.description = description;
        this.minSubtotalCents = minSubtotalCents;
    }

    public static PromoCode percentOff(String code, int percent, String description) {
        PromoCode promo = new PromoCode(code, Type.PERCENT_OFF, description, 0);
        promo.percentOff = percent;
        return promo;
    }

    public static PromoCode flatOff(String code, long amountOffCents, long minSubtotalCents, String description) {
        PromoCode promo = new PromoCode(code, Type.FLAT_OFF, description, minSubtotalCents);
        promo.amountOffCents = amountOffCents;
        return promo;
    }

    public static PromoCode buyXGetY(String code, String sku, int buy, int free, String description) {
        PromoCode promo = new PromoCode(code, Type.BUY_X_GET_Y, description, 0);
        promo.sku = sku;
        promo.buyQuantity = buy;
        promo.freeQuantity = free;
        return promo;
    }

    public void deactivate() {
        this.active = false;
    }

    public String getCode() {
        return code;
    }

    public Type getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public long getMinSubtotalCents() {
        return minSubtotalCents;
    }

    public Integer getPercentOff() {
        return percentOff;
    }

    public Long getAmountOffCents() {
        return amountOffCents;
    }

    public String getSku() {
        return sku;
    }

    public Integer getBuyQuantity() {
        return buyQuantity;
    }

    public Integer getFreeQuantity() {
        return freeQuantity;
    }

    public boolean isActive() {
        return active;
    }
}
