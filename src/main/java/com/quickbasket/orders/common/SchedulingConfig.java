package com.quickbasket.orders.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Switches on @Scheduled methods (see ReservationSweeper). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
