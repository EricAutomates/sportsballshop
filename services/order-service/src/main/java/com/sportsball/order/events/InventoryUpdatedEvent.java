package com.sportsball.order.events;

/**
 * Published by inventory-service to the "inventory-events" Kafka topic
 * once it has decided whether an order's items could be reserved.
 * status is either "CONFIRMED" or "OUT_OF_STOCK".
 */
public record InventoryUpdatedEvent(
        Long orderId,
        String status,
        String reason
) {
}
