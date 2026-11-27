package com.quickbasket.orders.delivery;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quickbasket.orders.common.BusinessRuleException;
import com.quickbasket.orders.common.NotFoundException;
import com.quickbasket.orders.common.QuickBasketProperties;

/**
 * Delivery slots. A slot can be booked until quickbasket.delivery.slot-cutoff-minutes
 * before it starts, and only while it has room.
 */
@Service
@Transactional
public class SlotService {

    private final DeliverySlotRepository slots;
    private final Duration cutoff;
    private final ZoneId zone;
    private final Clock clock;

    public SlotService(DeliverySlotRepository slots, QuickBasketProperties properties, Clock clock) {
        this.slots = slots;
        this.cutoff = Duration.ofMinutes(properties.delivery().slotCutoffMinutes());
        this.zone = ZoneId.of(properties.delivery().zone());
        this.clock = clock;
    }

    /** Bookable slots on {@code date}, or every upcoming bookable slot when date is null. */
    @Transactional(readOnly = true)
    public List<SlotResponse> bookableSlots(LocalDate date) {
        List<DeliverySlot> candidates = (date == null)
                ? slots.findByStartsAtAfterOrderByStartsAt(clock.instant())
                : slots.findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAt(
                        date.atStartOfDay(zone).toInstant(), date.plusDays(1).atStartOfDay(zone).toInstant());
        return candidates.stream().filter(this::isBookable).map(this::toResponse).toList();
    }

    public DeliverySlot book(Long slotId) {
        DeliverySlot slot = slots.findById(slotId).orElseThrow(() -> new NotFoundException("Slot", slotId));
        if (!clock.instant().isBefore(bookingClosesAt(slot))) {
            throw new BusinessRuleException("Slot " + slotId + " is closed for booking (closed at " + bookingClosesAt(slot) + ")");
        }
        if (slot.isFull()) {
            throw new BusinessRuleException("Slot " + slotId + " is full");
        }
        slot.book();
        return slot;
    }

    public void release(Long slotId) {
        slots.findById(slotId).ifPresent(DeliverySlot::release);
    }

    private boolean isBookable(DeliverySlot slot) {
        return clock.instant().isBefore(bookingClosesAt(slot)) && !slot.isFull();
    }

    private Instant bookingClosesAt(DeliverySlot slot) {
        return slot.getStartsAt().minus(cutoff);
    }

    private SlotResponse toResponse(DeliverySlot slot) {
        return new SlotResponse(slot.getId(), slot.getStartsAt(), slot.getEndsAt(),
                slot.getCapacity() - slot.getBooked(), bookingClosesAt(slot));
    }
}
