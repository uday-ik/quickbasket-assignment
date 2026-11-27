package com.quickbasket.orders.loyalty;

import java.time.Clock;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.quickbasket.orders.common.QuickBasketProperties;
import com.quickbasket.orders.order.Order;
import com.quickbasket.orders.order.OrderConfirmedEvent;
import com.quickbasket.orders.order.OrderRepository;

/**
 * Loyalty points: earned per whole dollar of the order's merchandise total
 * (quickbasket.loyalty.points-per-dollar), recorded in a per-customer ledger.
 */
@Service
public class LoyaltyService {

    private final LoyaltyRepository ledger;
    private final OrderRepository orders;
    private final int pointsPerDollar;
    private final Clock clock;

    public LoyaltyService(LoyaltyRepository ledger, OrderRepository orders, QuickBasketProperties properties, Clock clock) {
        this.ledger = ledger;
        this.orders = orders;
        this.pointsPerDollar = properties.loyalty().pointsPerDollar();
        this.clock = clock;
    }

    /**
     * Runs after the transaction that confirmed the order has committed
     * (not inside it), in a transaction of its own.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onOrderConfirmed(OrderConfirmedEvent event) {
        if (!ledger.findByOrderNumber(event.orderNumber()).isEmpty()) {
            return; // already awarded
        }
        Order order = orders.findById(event.orderId()).orElseThrow();
        long points = pointsFor(order);
        ledger.save(new LoyaltyEntry(event.customerId(), event.orderNumber(), points,
                "Earned on order " + event.orderNumber(), event.confirmedAt()));
    }

    /** Called when an order is cancelled: takes back whatever that order earned. */
    @Transactional
    public void reverse(Order order) {
        long earned = ledger.findByOrderNumber(order.getNumber()).stream().mapToLong(LoyaltyEntry::getPoints).sum();
        if (earned > 0) {
            ledger.save(new LoyaltyEntry(order.getCustomerId(), order.getNumber(), -earned,
                    "Reversed: order " + order.getNumber() + " cancelled", clock.instant()));
        }
    }

    @Transactional(readOnly = true)
    public LoyaltyStatement statementFor(Long customerId) {
        List<LoyaltyEntry> entries = ledger.findByCustomerIdOrderByRecordedAtDescIdDesc(customerId);
        long balance = entries.stream().mapToLong(LoyaltyEntry::getPoints).sum();
        return new LoyaltyStatement(customerId, balance, entries.stream().map(LoyaltyStatement.Entry::from).toList());
    }

    private long pointsFor(Order order) {
        long wholeDollars = order.getPricing().merchandiseTotalCents() / 100;
        return wholeDollars * pointsPerDollar;
    }
}
