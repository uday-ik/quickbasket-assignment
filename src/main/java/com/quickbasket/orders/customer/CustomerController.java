package com.quickbasket.orders.customer;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quickbasket.orders.loyalty.LoyaltyService;
import com.quickbasket.orders.loyalty.LoyaltyStatement;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final LoyaltyService loyaltyService;

    public CustomerController(CustomerService customerService, LoyaltyService loyaltyService) {
        this.customerService = customerService;
        this.loyaltyService = loyaltyService;
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        return customerService.get(id);
    }

    /** Points balance plus every ledger entry, newest first. */
    @GetMapping("/{id}/loyalty")
    public LoyaltyStatement loyalty(@PathVariable Long id) {
        customerService.load(id); // 404 for unknown customers
        return loyaltyService.statementFor(id);
    }
}
