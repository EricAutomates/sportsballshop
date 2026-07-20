package com.sportsball.order.events;

public record OrderItemEvent(Long productId, Integer quantity) {
}
