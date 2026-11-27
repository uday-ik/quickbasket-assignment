package com.quickbasket.orders.order;

import java.time.Clock;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbasket.orders.catalog.Product;
import com.quickbasket.orders.catalog.ProductService;
import com.quickbasket.orders.customer.Customer;
import com.quickbasket.orders.customer.CustomerService;
import com.quickbasket.orders.delivery.SlotService;
import com.quickbasket.orders.inventory.InventoryService;
import com.quickbasket.orders.order.dto.CheckoutRequest;
import com.quickbasket.orders.order.dto.OrderResponse;
import com.quickbasket.orders.pricing.PriceBreakdown;
import com.quickbasket.orders.pricing.PricingService;

/**
 * Turns a basket into a PENDING_PAYMENT order: prices it, books the delivery slot
 * and reserves the stock. All in one transaction: if any step fails, nothing is kept.
 */
@Service
@Transactional
public class CheckoutService {

    private final CustomerService customers;
    private final ProductService products;
    private final PricingService pricing;
    private final SlotService slots;
    private final InventoryService inventory;
    private final OrderRepository orders;
    private final Clock clock;

    public CheckoutService(CustomerService customers, ProductService products, PricingService pricing,
                           SlotService slots, InventoryService inventory, OrderRepository orders, Clock clock) {
        this.customers = customers;
        this.products = products;
        this.pricing = pricing;
        this.slots = slots;
        this.inventory = inventory;
        this.orders = orders;
        this.clock = clock;
    }

    public OrderResponse checkout(CheckoutRequest request) {
        Customer customer = customers.load(request.customerId());

        List<OrderLine> lines = request.lines().stream().map(this::toOrderLine).toList();
        List<String> codes = PricingService.normalise(request.promoCodes());
        PriceBreakdown price = pricing.price(lines, codes);

        slots.book(request.slotId());

        Order order = orders.save(new Order(customer.getId(), request.slotId(), lines, price, codes, clock.instant()));
        inventory.reserve(order.getId(), lines);

        return OrderResponse.from(order);
    }

    private OrderLine toOrderLine(CheckoutRequest.Line requested) {
        Product product = products.load(requested.sku());
        return new OrderLine(product.getSku(), product.getName(), product.getPriceCents(), requested.quantity());
    }
}
