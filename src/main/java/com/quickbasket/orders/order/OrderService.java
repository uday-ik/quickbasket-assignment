package com.quickbasket.orders.order;

import static com.quickbasket.orders.order.OrderStatus.CANCELLED;
import static com.quickbasket.orders.order.OrderStatus.CONFIRMED;
import static com.quickbasket.orders.order.OrderStatus.DELIVERED;
import static com.quickbasket.orders.order.OrderStatus.OUT_FOR_DELIVERY;
import static com.quickbasket.orders.order.OrderStatus.PACKED;
import static com.quickbasket.orders.order.OrderStatus.PENDING_PAYMENT;
import static com.quickbasket.orders.order.OrderStatus.UNDER_REVIEW;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbasket.orders.common.BusinessRuleException;
import com.quickbasket.orders.common.NotFoundException;
import com.quickbasket.orders.customer.Customer;
import com.quickbasket.orders.customer.CustomerService;
import com.quickbasket.orders.delivery.SlotService;
import com.quickbasket.orders.inventory.InventoryService;
import com.quickbasket.orders.loyalty.LoyaltyService;
import com.quickbasket.orders.order.dto.OrderResponse;
import com.quickbasket.orders.order.dto.PriceBreakdownResponse;
import com.quickbasket.orders.payment.PaymentService;
import com.quickbasket.orders.refund.RefundCalculator;
import com.quickbasket.orders.risk.RiskService;

/**
 * Everything that happens to an order after checkout: payment, ops review,
 * fulfilment steps and cancellation. Status changes always go through OrderStateMachine.
 */
@Service
@Transactional
public class OrderService {

    private final OrderRepository orders;
    private final OrderStateMachine stateMachine;
    private final PaymentService payments;
    private final InventoryService inventory;
    private final SlotService slots;
    private final CustomerService customers;
    private final RiskService risk;
    private final RefundCalculator refunds;
    private final LoyaltyService loyalty;
    private final Clock clock;

    public OrderService(OrderRepository orders, OrderStateMachine stateMachine, PaymentService payments,
                        InventoryService inventory, SlotService slots, CustomerService customers, RiskService risk,
                        RefundCalculator refunds, LoyaltyService loyalty, Clock clock) {
        this.orders = orders;
        this.stateMachine = stateMachine;
        this.payments = payments;
        this.inventory = inventory;
        this.slots = slots;
        this.customers = customers;
        this.risk = risk;
        this.refunds = refunds;
        this.loyalty = loyalty;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public OrderResponse get(String orderNumber) {
        return OrderResponse.from(load(orderNumber));
    }

    @Transactional(readOnly = true)
    public PriceBreakdownResponse priceBreakdown(String orderNumber) {
        return PriceBreakdownResponse.from(load(orderNumber));
    }

    /**
     * Charges the card, turns the stock reservation into a real deduction and
     * moves the order to CONFIRMED, or to UNDER_REVIEW if RiskService flags it.
     */
    public OrderResponse pay(String orderNumber, String cardToken) {
        Order order = load(orderNumber);
        if (order.getStatus() != PENDING_PAYMENT) {
            throw new BusinessRuleException("Order " + orderNumber + " is not awaiting payment (status " + order.getStatus() + ")");
        }

        String chargeId = payments.charge(order, cardToken);
        order.markPaid(chargeId, clock.instant());
        inventory.commitReservations(order.getId());

        Customer customer = customers.load(order.getCustomerId());
        OrderStatus next = risk.requiresReview(customer, order) ? UNDER_REVIEW : CONFIRMED;
        stateMachine.transition(order, next);

        return OrderResponse.from(order);
    }

    /** Ops action: releases an order that RiskService held back. */
    public OrderResponse approveReview(String orderNumber) {
        Order order = load(orderNumber);
        if (order.getStatus() != UNDER_REVIEW) {
            throw new BusinessRuleException("Order " + orderNumber + " is not under review (status " + order.getStatus() + ")");
        }
        stateMachine.transition(order, CONFIRMED);
        return OrderResponse.from(order);
    }

    public OrderResponse pack(String orderNumber) {
        return advance(orderNumber, PACKED);
    }

    public OrderResponse dispatch(String orderNumber) {
        return advance(orderNumber, OUT_FOR_DELIVERY);
    }

    public OrderResponse deliver(String orderNumber) {
        return advance(orderNumber, DELIVERED);
    }

    /** Customer cancels. Stock and the slot are given back, and any charge is refunded. */
    public OrderResponse cancel(String orderNumber) {
        Order order = load(orderNumber);
        stateMachine.check(order, CANCELLED);

        long refund = refunds.refundFor(order);
        if (order.isPaid()) {
            inventory.restock(order.getLines());
            loyalty.reverse(order);
        } else {
            inventory.releaseReservations(order.getId());
        }
        slots.release(order.getSlotId());
        if (refund > 0) {
            payments.refund(order, refund);
        }

        order.recordCancellation("Cancelled by customer", refund);
        stateMachine.transition(order, CANCELLED);
        return OrderResponse.from(order);
    }

    /** Called by ReservationSweeper when an order's stock hold has run out. */
    public void expireUnpaid(Long orderId) {
        Order order = orders.findById(orderId).orElse(null);
        if (order == null || order.getStatus() != PENDING_PAYMENT) {
            inventory.releaseReservations(orderId);
            return;
        }
        inventory.releaseReservations(orderId);
        slots.release(order.getSlotId());
        order.recordCancellation("Payment not received in time", 0);
        stateMachine.transition(order, CANCELLED);
    }

    private OrderResponse advance(String orderNumber, OrderStatus next) {
        Order order = load(orderNumber);
        stateMachine.transition(order, next);
        return OrderResponse.from(order);
    }

    private Order load(String orderNumber) {
        return Order.idFromNumber(orderNumber)
                .flatMap(orders::findById)
                .orElseThrow(() -> new NotFoundException("Order", orderNumber));
    }
}
