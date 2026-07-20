package com.sportsball.notification.events;

import java.util.List;

public record OrderCreatedEvent(
        Long orderId,
        String customerName,
        String customerEmail,
        List<OrderItemEvent> items
) {
}
