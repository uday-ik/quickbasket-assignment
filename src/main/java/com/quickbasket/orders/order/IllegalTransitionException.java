package com.quickbasket.orders.order;

import com.quickbasket.orders.common.BusinessRuleException;

/** An order was asked to move to a status it cannot reach from where it is. Mapped to HTTP 409. */
public class IllegalTransitionException extends BusinessRuleException {

    public IllegalTransitionException(String orderNumber, OrderStatus from, OrderStatus to) {
        super("Order " + orderNumber + " cannot move from " + from + " to " + to);
    }
}
