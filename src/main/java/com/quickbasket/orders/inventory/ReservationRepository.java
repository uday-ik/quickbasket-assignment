package com.quickbasket.orders.inventory;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** Units of a product currently held by reservations. */
    @Query("select coalesce(sum(r.quantity), 0) from Reservation r where r.sku = :sku")
    int totalReserved(String sku);

    List<Reservation> findByOrderId(Long orderId);

    List<Reservation> findByExpiresAtLessThanEqualOrderByExpiresAt(Instant cutoff);
}
