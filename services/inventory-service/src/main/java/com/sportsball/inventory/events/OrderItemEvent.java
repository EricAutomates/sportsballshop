package com.sportsball.inventory.events;

public record OrderItemEvent(Long productId, Integer quantity) {
}
