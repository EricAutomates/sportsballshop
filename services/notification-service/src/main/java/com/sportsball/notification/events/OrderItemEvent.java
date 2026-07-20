package com.sportsball.notification.events;

public record OrderItemEvent(Long productId, Integer quantity) {
}
