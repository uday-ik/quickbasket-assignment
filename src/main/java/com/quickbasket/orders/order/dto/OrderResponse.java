package com.quickbasket.orders.order.dto;

import java.time.Instant;
import java.util.List;

import com.quickbasket.orders.order.Order;
import com.quickbasket.orders.order.OrderLine;
import com.quickbasket.orders.order.OrderStatus;

/** What the API returns for an order. Entities are never serialised directly. */
public record OrderResponse(
        String id,
        Long customerId,
        OrderStatus status,
        List<Line> lines,
        Long slotId,
        long totalCents,
        Instant createdAt,
        Instant paidAt,
        Instant confirmedAt,
        Instant cancelledAt,
        Long refundCents,
        String cancellationReason) {

    public record Line(String sku, String name, long unitPriceCents, int quantity, long lineTotalCents) {

        static Line from(OrderLine line) {
            return new Line(line.getSku(), line.getProductName(), line.getUnitPriceCents(),
                    line.getQuantity(), line.lineTotalCents());
        }
    }

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getNumber(),
                order.getCustomerId(),
                order.getStatus(),
                order.getLines().stream().map(Line::from).toList(),
                order.getSlotId(),
                order.getPricing().getTotalCents(),
                order.getCreatedAt(),
                order.getPaidAt(),
                order.getConfirmedAt(),
                order.getCancelledAt(),
                order.getRefundCents(),
                order.getCancellationReason());
    }
}
