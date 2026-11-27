package com.quickbasket.orders.order.dto;

import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/orders/{id}/pay. The token stands in for the customer's card. */
public record PayRequest(@NotBlank String cardToken) {
}
