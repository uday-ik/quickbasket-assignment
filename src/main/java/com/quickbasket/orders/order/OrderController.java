package com.quickbasket.orders.order;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quickbasket.orders.order.dto.CheckoutRequest;
import com.quickbasket.orders.order.dto.OrderResponse;
import com.quickbasket.orders.order.dto.PayRequest;
import com.quickbasket.orders.order.dto.PriceBreakdownResponse;

/** Order endpoints. {id} is the order number, e.g. QB-1001. */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CheckoutService checkoutService;
    private final OrderService orderService;

    public OrderController(CheckoutService checkoutService, OrderService orderService) {
        this.checkoutService = checkoutService;
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        OrderResponse created = checkoutService.checkout(request);
        return ResponseEntity.created(URI.create("/api/orders/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable String id) {
        return orderService.get(id);
    }

    @GetMapping("/{id}/price-breakdown")
    public PriceBreakdownResponse priceBreakdown(@PathVariable String id) {
        return orderService.priceBreakdown(id);
    }

    @PostMapping("/{id}/pay")
    public OrderResponse pay(@PathVariable String id, @Valid @RequestBody PayRequest request) {
        return orderService.pay(id, request.cardToken());
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable String id) {
        return orderService.cancel(id);
    }

    /** Ops only: release an order that is UNDER_REVIEW. */
    @PostMapping("/{id}/review/approve")
    public OrderResponse approveReview(@PathVariable String id) {
        return orderService.approveReview(id);
    }

    @PostMapping("/{id}/pack")
    public OrderResponse pack(@PathVariable String id) {
        return orderService.pack(id);
    }

    @PostMapping("/{id}/dispatch")
    public OrderResponse dispatch(@PathVariable String id) {
        return orderService.dispatch(id);
    }

    @PostMapping("/{id}/deliver")
    public OrderResponse deliver(@PathVariable String id) {
        return orderService.deliver(id);
    }
}
