package com.quickbasket.orders.common;

import static com.quickbasket.orders.order.OrderStatus.CONFIRMED;
import static com.quickbasket.orders.order.OrderStatus.DELIVERED;
import static com.quickbasket.orders.order.OrderStatus.OUT_FOR_DELIVERY;
import static com.quickbasket.orders.order.OrderStatus.PACKED;
import static com.quickbasket.orders.order.OrderStatus.UNDER_REVIEW;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.quickbasket.orders.catalog.Product;
import com.quickbasket.orders.catalog.ProductRepository;
import com.quickbasket.orders.customer.Customer;
import com.quickbasket.orders.customer.CustomerRepository;
import com.quickbasket.orders.delivery.DeliverySlot;
import com.quickbasket.orders.delivery.DeliverySlotRepository;
import com.quickbasket.orders.inventory.InventoryService;
import com.quickbasket.orders.inventory.StockItem;
import com.quickbasket.orders.inventory.StockItemRepository;
import com.quickbasket.orders.order.Order;
import com.quickbasket.orders.order.OrderLine;
import com.quickbasket.orders.order.OrderRepository;
import com.quickbasket.orders.order.OrderService;
import com.quickbasket.orders.order.OrderStateMachine;
import com.quickbasket.orders.pricing.PricingService;
import com.quickbasket.orders.pricing.PromoCode;
import com.quickbasket.orders.pricing.PromoCodeRepository;
import com.quickbasket.orders.risk.RiskService;

/**
 * Seeds the in-memory database with realistic demo data on startup.
 * Not loaded under the "test" profile, so tests start from an empty database.
 *
 * Every timestamp is relative to the injected Clock, so the data always looks "live":
 * restart the app and the history is rebuilt around the new "now". Prices, review
 * decisions, status changes and cancellations go through the real services.
 */
@Component
@Profile("!test")
public class DemoDataLoader implements CommandLineRunner {

    private final ProductRepository products;
    private final StockItemRepository stock;
    private final PromoCodeRepository promoCodes;
    private final CustomerRepository customers;
    private final DeliverySlotRepository slots;
    private final OrderRepository orders;
    private final PricingService pricing;
    private final OrderStateMachine stateMachine;
    private final RiskService risk;
    private final InventoryService inventory;
    private final OrderService orderService;
    private final TransactionTemplate transaction;
    private final Clock clock;

    public DemoDataLoader(ProductRepository products, StockItemRepository stock, PromoCodeRepository promoCodes,
                          CustomerRepository customers, DeliverySlotRepository slots, OrderRepository orders,
                          PricingService pricing, OrderStateMachine stateMachine, RiskService risk,
                          InventoryService inventory, OrderService orderService,
                          PlatformTransactionManager transactionManager, Clock clock) {
        this.products = products;
        this.stock = stock;
        this.promoCodes = promoCodes;
        this.customers = customers;
        this.slots = slots;
        this.orders = orders;
        this.pricing = pricing;
        this.stateMachine = stateMachine;
        this.risk = risk;
        this.inventory = inventory;
        this.orderService = orderService;
        this.transaction = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    @Override
    public void run(String... args) {
        Instant now = clock.instant();
        String cancelledLater = transaction.execute(tx -> seed(now));
        // Cancelled in its own transaction, through the normal customer cancel path.
        orderService.cancel(cancelledLater);
    }

    /** @return the number of the order that the customer then cancels */
    private String seed(Instant now) {
        seedCatalog();

        Customer maya = customer("Maya Chen", "maya.chen@example.com", now.minus(days(410)));
        Customer daniel = customer("Daniel Okafor", "daniel.okafor@example.com", now.minus(days(730)));
        customer("Sam Rivera", "sam.rivera@example.com", now.minus(days(95)));
        Customer jordan = customer("Jordan Lee", "jordan.lee@example.com", now.minus(days(3)));
        Customer aisha = customer("Aisha Khan", "aisha.khan@example.com", now.minus(days(5)));
        Customer tom = customer("Tom Becker", "tom.becker@example.com", now.minus(days(220)));
        Customer lena = customer("Lena Fischer", "lena.fischer@example.com", now.minus(days(60)));
        Customer raj = customer("Raj Patel", "raj.patel@example.com", now.minus(days(30)));

        // One-hour delivery slots for the next 36 hours. The fifth one is already fully booked.
        Instant hour = now.truncatedTo(ChronoUnit.HOURS);
        List<DeliverySlot> upcoming = new ArrayList<>();
        for (int i = 1; i <= 36; i++) {
            DeliverySlot slot = new DeliverySlot(hour.plus(hours(i)), hour.plus(hours(i + 1)), i == 5 ? 2 : 20);
            if (i == 5) {
                slot.book();
                slot.book();
            }
            upcoming.add(slots.save(slot));
        }

        // QB-1001 - Maya, delivered yesterday
        Order o1001 = order(maya, pastSlot(hour.minus(hours(24))), now.minus(hours(26)), List.of("FRESH15"),
                line("SAL-FIL", 1), line("BRD-SOUR", 2), line("EGG-12", 2));
        pay(maya, o1001, now.minus(hours(26)).plus(minutes(2)));
        deliver(o1001, now.minus(hours(25)));

        // QB-1002 - Daniel, delivered two days ago
        Order o1002 = order(daniel, pastSlot(hour.minus(hours(47))), now.minus(hours(50)), List.of("SAVE5", "FRESH15"),
                line("COF-WB-12", 2), line("OLV-500", 1), line("SAL-FIL", 1), line("MLK-OAT-64", 1));
        pay(daniel, o1002, now.minus(hours(50)).plus(minutes(3)));
        deliver(o1002, now.minus(hours(48)));

        // QB-1003 - Jordan, paid yesterday evening
        Order o1003 = order(jordan, pastSlot(hour.minus(hours(20))), now.minus(hours(22)).minus(minutes(6)), List.of(),
                line("RIB-EYE", 4), line("SAL-FIL", 3), line("COF-WB-12", 2), line("OLV-500", 1));
        pay(jordan, o1003, now.minus(hours(22)));

        // QB-1004 - Aisha's first order, delivered four days ago
        Order o1004 = order(aisha, pastSlot(hour.minus(days(4)).plus(hours(2))), now.minus(days(4)), List.of(),
                line("EGG-12", 1), line("BRD-SOUR", 1), line("STR-1LB", 2));
        pay(aisha, o1004, now.minus(days(4)).plus(minutes(3)));
        deliver(o1004, now.minus(days(4)).plus(hours(1)));

        // QB-1005 - Aisha, paid seven hours ago
        Order o1005 = order(aisha, upcoming.get(7), now.minus(hours(7)).minus(minutes(4)), List.of(),
                line("DET-LAUN", 2), line("SAL-FIL", 4), line("RIB-EYE", 2), line("SPK-12", 3));
        pay(aisha, o1005, now.minus(hours(7)));

        // QB-1006 - Tom, paid an hour ago (cancelled by the customer after seeding, see run())
        Order o1006 = order(tom, upcoming.get(2), now.minus(minutes(55)), List.of(),
                line("STR-1LB", 2), line("MLK-OAT-64", 2), line("BRD-SOUR", 1), line("EGG-12", 1));
        pay(tom, o1006, now.minus(minutes(50)));

        // QB-1007 and QB-1008 - checked out just now, not paid yet
        Order o1007 = order(lena, upcoming.get(3), now, List.of(), line("AVO-HASS", 1), line("BAN-BUNCH", 1));
        inventory.reserve(o1007.getId(), o1007.getLines(), now);
        Order o1008 = order(raj, upcoming.get(3), now, List.of(), line("AVO-HASS", 1), line("SPK-12", 1));
        inventory.reserve(o1008.getId(), o1008.getLines(), now);

        // QB-1009 - Daniel, paid 40 minutes ago, waiting to be packed
        Order o1009 = order(daniel, upcoming.get(1), now.minus(minutes(42)), List.of(),
                line("COF-WB-12", 1), line("SAL-FIL", 2), line("BRD-SOUR", 1));
        pay(daniel, o1009, now.minus(minutes(40)));

        return o1006.getNumber();
    }

    private void seedCatalog() {
        product("AVO-HASS", "Hass avocado", 199, "PRODUCE", 3);
        product("BAN-BUNCH", "Bananas, bunch of 6", 149, "PRODUCE", 80);
        product("STR-1LB", "Strawberries, 1 lb", 450, "PRODUCE", 40);
        product("MLK-OAT-64", "Oat milk, 64 oz", 475, "DAIRY", 30);
        product("EGG-12", "Free-range eggs, dozen", 550, "DAIRY", 50);
        product("BRD-SOUR", "Sourdough loaf", 650, "BAKERY", 20);
        product("COF-WB-12", "Whole bean coffee, 12 oz", 1395, "PANTRY", 25);
        product("OLV-500", "Extra-virgin olive oil, 500 ml", 1150, "PANTRY", 25);
        product("SAL-FIL", "Atlantic salmon fillet, 1 lb", 1600, "MEAT", 15);
        product("RIB-EYE", "Ribeye steak, 1 lb", 2199, "MEAT", 12);
        product("DET-LAUN", "Laundry detergent, 64 loads", 1699, "HOUSEHOLD", 20);
        product("SPK-12", "Sparkling water, 12-pack", 599, "BEVERAGES", 40);

        promoCodes.save(PromoCode.percentOff("FRESH15", 15, "15% off your basket"));
        promoCodes.save(PromoCode.flatOff("SAVE5", 500, 3000, "$5 off when you spend $30 or more"));
        promoCodes.save(PromoCode.buyXGetY("BOGO-AVOCADO", "AVO-HASS", 1, 1, "Buy one avocado, get one free"));
        PromoCode spring = PromoCode.percentOff("SPRING10", 10, "Spring campaign: 10% off");
        spring.deactivate();
        promoCodes.save(spring);
    }

    private void product(String sku, String name, long priceCents, String category, int onHand) {
        products.save(new Product(sku, name, priceCents, category));
        stock.save(new StockItem(sku, onHand));
    }

    private Customer customer(String name, String email, Instant createdAt) {
        return customers.save(new Customer(name, email, createdAt));
    }

    private DeliverySlot pastSlot(Instant startsAt) {
        return slots.save(new DeliverySlot(startsAt, startsAt.plus(hours(1)), 20));
    }

    private OrderLine line(String sku, int quantity) {
        Product product = products.findById(sku).orElseThrow();
        return new OrderLine(sku, product.getName(), product.getPriceCents(), quantity);
    }

    private Order order(Customer customer, DeliverySlot slot, Instant createdAt, List<String> codes, OrderLine... lines) {
        List<OrderLine> lineList = List.of(lines);
        slot.book();
        return orders.save(new Order(customer.getId(), slot.getId(), lineList, pricing.price(lineList, codes), codes, createdAt));
    }

    private void pay(Customer customer, Order order, Instant paidAt) {
        order.markPaid("ch_seed_" + order.getId(), paidAt);
        stateMachine.transition(order, risk.requiresReview(customer, order) ? UNDER_REVIEW : CONFIRMED, paidAt);
    }

    private void deliver(Order order, Instant packedAt) {
        stateMachine.transition(order, PACKED, packedAt);
        stateMachine.transition(order, OUT_FOR_DELIVERY, packedAt.plus(minutes(10)));
        stateMachine.transition(order, DELIVERED, packedAt.plus(minutes(35)));
    }

    private static Duration minutes(long m) {
        return Duration.ofMinutes(m);
    }

    private static Duration hours(long h) {
        return Duration.ofHours(h);
    }

    private static Duration days(long d) {
        return Duration.ofDays(d);
    }
}
