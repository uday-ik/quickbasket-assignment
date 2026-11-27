package com.quickbasket.orders.order;

import static com.quickbasket.orders.order.OrderStatus.CANCELLED;
import static com.quickbasket.orders.order.OrderStatus.CONFIRMED;
import static com.quickbasket.orders.order.OrderStatus.DELIVERED;
import static com.quickbasket.orders.order.OrderStatus.OUT_FOR_DELIVERY;
import static com.quickbasket.orders.order.OrderStatus.PACKED;
import static com.quickbasket.orders.order.OrderStatus.PENDING_PAYMENT;
import static com.quickbasket.orders.order.OrderStatus.UNDER_REVIEW;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * The only place an order's status changes. ALLOWED lists every legal move;
 * anything else is rejected with IllegalTransitionException (HTTP 409).
 */
@Component
public class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED.put(PENDING_PAYMENT, EnumSet.of(CONFIRMED, UNDER_REVIEW, CANCELLED));
        ALLOWED.put(UNDER_REVIEW, EnumSet.of(CONFIRMED, CANCELLED));
        ALLOWED.put(CONFIRMED, EnumSet.of(PACKED, CANCELLED));
        ALLOWED.put(PACKED, EnumSet.of(OUT_FOR_DELIVERY));
        ALLOWED.put(OUT_FOR_DELIVERY, EnumSet.of(DELIVERED));
        ALLOWED.put(DELIVERED, EnumSet.noneOf(OrderStatus.class));
        ALLOWED.put(CANCELLED, EnumSet.noneOf(OrderStatus.class));
    }

    private final ApplicationEventPublisher events;
    private final Clock clock;

    public OrderStateMachine(ApplicationEventPublisher events, Clock clock) {
        this.events = events;
        this.clock = clock;
    }

    public boolean canMove(OrderStatus from, OrderStatus to) {
        return ALLOWED.get(from).contains(to);
    }

    /** Throws IllegalTransitionException if the order cannot move to {@code next}. */
    public void check(Order order, OrderStatus next) {
        if (!canMove(order.getStatus(), next)) {
            throw new IllegalTransitionException(order.getNumber(), order.getStatus(), next);
        }
    }

    public void transition(Order order, OrderStatus next) {
        transition(order, next, clock.instant());
    }

    /** Moves the order and, when it becomes CONFIRMED, publishes an OrderConfirmedEvent. */
    public void transition(Order order, OrderStatus next, Instant at) {
        check(order, next);
        order.changeStatus(next, at);
        if (next == CONFIRMED) {
            events.publishEvent(new OrderConfirmedEvent(order.getId(), order.getNumber(), order.getCustomerId(), at));
        }
    }
}
