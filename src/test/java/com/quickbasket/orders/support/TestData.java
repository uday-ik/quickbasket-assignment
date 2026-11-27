package com.quickbasket.orders.support;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;

import com.quickbasket.orders.catalog.Product;
import com.quickbasket.orders.catalog.ProductRepository;
import com.quickbasket.orders.customer.Customer;
import com.quickbasket.orders.customer.CustomerRepository;
import com.quickbasket.orders.delivery.DeliverySlot;
import com.quickbasket.orders.delivery.DeliverySlotRepository;
import com.quickbasket.orders.inventory.StockItem;
import com.quickbasket.orders.inventory.StockItemRepository;
import com.quickbasket.orders.pricing.PromoCode;
import com.quickbasket.orders.pricing.PromoCodeRepository;

/**
 * Builds the small world each test needs. Tests share one Spring context (and one database),
 * so reset() empties every table before each test.
 */
@TestComponent
public class TestData {

    private final JdbcTemplate jdbc;
    private final ProductRepository products;
    private final StockItemRepository stock;
    private final PromoCodeRepository promoCodes;
    private final CustomerRepository customers;
    private final DeliverySlotRepository slots;
    private final MutableClock clock;

    public TestData(JdbcTemplate jdbc, ProductRepository products, StockItemRepository stock,
                    PromoCodeRepository promoCodes, CustomerRepository customers, DeliverySlotRepository slots,
                    MutableClock clock) {
        this.jdbc = jdbc;
        this.products = products;
        this.stock = stock;
        this.promoCodes = promoCodes;
        this.customers = customers;
        this.slots = slots;
        this.clock = clock;
    }

    public void reset() {
        List<String> tables = jdbc.queryForList(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_TYPE = 'BASE TABLE'",
                String.class);
        jdbc.execute("SET REFERENTIAL_INTEGRITY FALSE");
        tables.forEach(table -> jdbc.execute("TRUNCATE TABLE " + table));
        jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");
    }

    /** The products and promo codes most tests use. */
    public void standardCatalog() {
        product("AVO-HASS", 199, 10);
        product("BAN-BUNCH", 149, 50);
        product("STR-1LB", 450, 50);
        product("EGG-12", 550, 50);
        product("BRD-SOUR", 650, 50);
        product("SAL-FIL", 1600, 50);
        product("RIB-EYE", 2199, 50);
        product("BOX-1500", 1500, 50);

        promoCodes.save(PromoCode.percentOff("FRESH15", 15, "15% off"));
        promoCodes.save(PromoCode.flatOff("SAVE5", 500, 3000, "$5 off $30+"));
        promoCodes.save(PromoCode.buyXGetY("BOGO-AVOCADO", "AVO-HASS", 1, 1, "BOGO avocados"));
        PromoCode retired = PromoCode.percentOff("SPRING10", 10, "retired");
        retired.deactivate();
        promoCodes.save(retired);
    }

    public void product(String sku, long priceCents, int onHand) {
        products.save(new Product(sku, sku + " (test)", priceCents, "TEST"));
        stock.save(new StockItem(sku, onHand));
    }

    /** @return the new customer's id */
    public long customer(String name, Duration accountAge) {
        String email = name.toLowerCase(Locale.ROOT).replace(' ', '.') + "@test.example";
        return customers.save(new Customer(name, email, clock.instant().minus(accountAge))).getId();
    }

    /** A customer whose account is well over a year old. */
    public long establishedCustomer() {
        return customer("Established Shopper", Duration.ofDays(400));
    }

    /** @return the new slot's id */
    public long slotStartingIn(Duration fromNow, int capacity) {
        DeliverySlot slot = new DeliverySlot(clock.instant().plus(fromNow), clock.instant().plus(fromNow).plusSeconds(3600), capacity);
        return slots.save(slot).getId();
    }

    /** A roomy slot three hours from now. */
    public long openSlot() {
        return slotStartingIn(Duration.ofHours(3), 50);
    }
}
