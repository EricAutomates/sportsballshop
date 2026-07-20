package com.sportsball.notification.events;

public record InventoryUpdatedEvent(
        Long orderId,
        String status,
        String reason
) {
}
