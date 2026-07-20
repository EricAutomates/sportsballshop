package com.sportsball.order.client;

import java.math.BigDecimal;

/**
 * Mirrors the subset of product-service's ProductResponse fields that
 * order-service actually needs. Each microservice owns its own view
 * of shared data rather than sharing a library.
 */
public record ProductDto(
        Long id,
        String name,
        BigDecimal price
) {
}
