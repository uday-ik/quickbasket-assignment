package com.quickbasket.orders.order;

import static com.quickbasket.orders.order.OrderStatus.CANCELLED;
import static com.quickbasket.orders.order.OrderStatus.CONFIRMED;
import static com.quickbasket.orders.order.OrderStatus.DELIVERED;
import static com.quickbasket.orders.order.OrderStatus.OUT_FOR_DELIVERY;
import static com.quickbasket.orders.order.OrderStatus.PACKED;
import static com.quickbasket.orders.order.OrderStatus.PENDING_PAYMENT;
import static com.quickbasket.orders.order.OrderStatus.UNDER_REVIEW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.quickbasket.orders.pricing.PriceBreakdown;
import com.quickbasket.orders.support.MutableClock;
import com.quickbasket.orders.support.TestClockConfig;

/** Plain unit test of the allowed-transition map. */
class OrderStateMachineTest {

    private final List<Object> published = new ArrayList<>();
    private final OrderStateMachine machine = new OrderStateMachine(published::add, new MutableClock(TestClockConfig.START));

    private static Order newOrder() {
        return new Order(1L, 1L, List.of(new OrderLine("EGG-12", "Eggs", 550, 1)),
                new PriceBreakdown(550, null, 0, 499), List.of(), TestClockConfig.START);
    }

    @Test
    void theNormalJourneyIsAllowed() {
        Order order = newOrder();
        for (OrderStatus next : List.of(CONFIRMED, PACKED, OUT_FOR_DELIVERY, DELIVERED)) {
            machine.transition(order, next);
        }
        assertThat(order.getStatus()).isEqualTo(DELIVERED);
    }

    @Test
    void stepsCannotBeSkipped() {
        assertThat(machine.canMove(PENDING_PAYMENT, PACKED)).isFalse();
        assertThat(machine.canMove(CONFIRMED, OUT_FOR_DELIVERY)).isFalse();
        assertThat(machine.canMove(UNDER_REVIEW, PACKED)).isFalse();

        Order order = newOrder();
        assertThatThrownBy(() -> machine.transition(order, DELIVERED))
                .isInstanceOf(IllegalTransitionException.class)
                .hasMessageContaining("cannot move from PENDING_PAYMENT to DELIVERED");
    }

    @Test
    void cancellationIsOnlyPossibleBeforePacking() {
        assertThat(machine.canMove(PENDING_PAYMENT, CANCELLED)).isTrue();
        assertThat(machine.canMove(UNDER_REVIEW, CANCELLED)).isTrue();
        assertThat(machine.canMove(CONFIRMED, CANCELLED)).isTrue();
        assertThat(machine.canMove(PACKED, CANCELLED)).isFalse();
        assertThat(machine.canMove(OUT_FOR_DELIVERY, CANCELLED)).isFalse();
        for (OrderStatus any : OrderStatus.values()) {
            assertThat(machine.canMove(DELIVERED, any)).isFalse();
            assertThat(machine.canMove(CANCELLED, any)).isFalse();
        }
    }

    @Test
    void reachingConfirmedPublishesAnOrderConfirmedEvent() {
        Order order = newOrder();
        machine.transition(order, UNDER_REVIEW);
        assertThat(published).isEmpty();

        machine.transition(order, CONFIRMED);

        assertThat(published).hasSize(1).first().isInstanceOf(OrderConfirmedEvent.class);
        assertThat(order.getConfirmedAt()).isEqualTo(TestClockConfig.START);
    }
}
