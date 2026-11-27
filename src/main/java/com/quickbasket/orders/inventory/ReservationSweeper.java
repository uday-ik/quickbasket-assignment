package com.quickbasket.orders.inventory;

import java.time.Clock;
import java.util.LinkedHashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.quickbasket.orders.order.OrderService;

/**
 * Background job: finds reservations whose hold time has run out and hands their
 * orders to OrderService.expireUnpaid. Runs every quickbasket.inventory.sweep-interval.
 */
@Component
public class ReservationSweeper {

    private static final Logger log = LoggerFactory.getLogger(ReservationSweeper.class);

    private final ReservationRepository reservations;
    private final OrderService orderService;
    private final Clock clock;

    public ReservationSweeper(ReservationRepository reservations, OrderService orderService, Clock clock) {
        this.reservations = reservations;
        this.orderService = orderService;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${quickbasket.inventory.sweep-interval}",
               initialDelayString = "${quickbasket.inventory.sweep-interval}")
    public void run() {
        int expired = sweep();
        if (expired > 0) {
            log.info("Released reservations for {} unpaid order(s)", expired);
        }
    }

    /** @return how many orders had expired reservations */
    public int sweep() {
        Set<Long> orderIds = new LinkedHashSet<>();
        for (Reservation reservation : reservations.findByExpiresAtLessThanEqualOrderByExpiresAt(clock.instant())) {
            orderIds.add(reservation.getOrderId());
        }
        orderIds.forEach(orderService::expireUnpaid);
        return orderIds.size();
    }
}
