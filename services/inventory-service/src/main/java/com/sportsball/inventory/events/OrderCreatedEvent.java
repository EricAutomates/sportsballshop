package com.sportsball.inventory.events;

import java.util.List;

/**
 * Consumed from the "order-events" Kafka topic. Field names/shape must
 * stay in sync with order-service's OrderCreatedEvent producer contract.
 */
public record OrderCreatedEvent(
        Long orderId,
        String customerName,
        String customerEmail,
        List<OrderItemEvent> items
) {
}
