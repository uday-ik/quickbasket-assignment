package com.quickbasket.orders.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body of POST /api/orders. Validated before the controller method runs.
 *
 * <pre>
 * {"customerId": 1, "slotId": 12, "promoCodes": ["FRESH15"],
 *  "lines": [{"sku": "AVO-HASS", "quantity": 2}]}
 * </pre>
 */
public record CheckoutRequest(
        @NotNull Long customerId,
        @NotEmpty List<@Valid Line> lines,
        @Size(max = 2) List<String> promoCodes,
        @NotNull Long slotId) {

    public record Line(@NotBlank String sku, @Min(1) int quantity) {
    }
}
