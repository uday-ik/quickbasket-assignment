package com.quickbasket.orders.inventory;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbasket.orders.common.NotFoundException;
import com.quickbasket.orders.common.QuickBasketProperties;
import com.quickbasket.orders.order.OrderLine;

/**
 * Stock levels and reservations.
 *
 * available = onHand - units held by reservations.
 */
@Service
@Transactional
public class InventoryService {

    private final StockItemRepository stock;
    private final ReservationRepository reservations;
    private final Duration reservationTtl;
    private final Clock clock;

    public InventoryService(StockItemRepository stock, ReservationRepository reservations,
                            QuickBasketProperties properties, Clock clock) {
        this.stock = stock;
        this.reservations = reservations;
        this.reservationTtl = properties.inventory().reservationTtl();
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse availabilityOf(String sku) {
        StockItem item = load(sku);
        int reserved = reservations.totalReserved(sku);
        return new AvailabilityResponse(sku, item.getOnHand(), reserved, item.getOnHand() - reserved);
    }

    /** Holds stock for a newly checked-out order. Throws OutOfStockException if any line can't be covered. */
    public void reserve(Long orderId, List<OrderLine> lines) {
        reserve(orderId, lines, clock.instant());
    }

    public void reserve(Long orderId, List<OrderLine> lines, Instant at) {
        for (OrderLine line : lines) {
            int available = availabilityOf(line.getSku()).available();
            if (line.getQuantity() > available) {
                throw new OutOfStockException(line.getSku(), line.getQuantity(), available);
            }
            reservations.save(new Reservation(orderId, line.getSku(), line.getQuantity(), at, at.plus(reservationTtl)));
        }
    }

    /** Payment went through: the held units now really leave the shelf. */
    public void commitReservations(Long orderId) {
        for (Reservation reservation : reservations.findByOrderId(orderId)) {
            load(reservation.getSku()).deduct(reservation.getQuantity());
            reservations.delete(reservation);
        }
    }

    /** Drops the holds for an order that will not be paid. */
    public void releaseReservations(Long orderId) {
        reservations.deleteAll(reservations.findByOrderId(orderId));
    }

    /** Puts the units of a paid order back on the shelf. */
    public void restock(List<OrderLine> lines) {
        for (OrderLine line : lines) {
            load(line.getSku()).restock(line.getQuantity());
        }
    }

    private StockItem load(String sku) {
        return stock.findById(sku).orElseThrow(() -> new NotFoundException("Product", sku));
    }
}
