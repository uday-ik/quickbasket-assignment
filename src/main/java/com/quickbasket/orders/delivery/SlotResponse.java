package com.quickbasket.orders.delivery;

import java.time.Instant;

/** A bookable slot as the API shows it. */
public record SlotResponse(Long id, Instant startsAt, Instant endsAt, int remaining, Instant bookingClosesAt) {
}
