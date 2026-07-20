package com.sportsball.inventory.events;

/**
 * Published to the "inventory-events" Kafka topic once inventory-service
 * has decided whether an order's items could be reserved.
 * status is either "CONFIRMED" or "OUT_OF_STOCK".
 */
public record InventoryUpdatedEvent(
        Long orderId,
        String status,
        String reason
) {
}
