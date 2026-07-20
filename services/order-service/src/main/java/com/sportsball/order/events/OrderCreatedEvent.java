package com.sportsball.order.events;

import java.util.List;

/**
 * Published by order-service to the "order-events" Kafka topic whenever
 * a new order is created. Consumed by inventory-service (to reserve stock)
 * and notification-service (to simulate a confirmation email).
 */
public record OrderCreatedEvent(
        Long orderId,
        String customerName,
        String customerEmail,
        List<OrderItemEvent> items
) {
}
