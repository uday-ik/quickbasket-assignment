package com.quickbasket.orders.customer;

import java.time.Instant;

/** What the API returns for a customer. */
public record CustomerResponse(Long id, String name, String email, Instant createdAt) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail(), customer.getCreatedAt());
    }
}
