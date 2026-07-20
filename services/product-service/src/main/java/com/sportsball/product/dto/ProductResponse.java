package com.sportsball.product.dto;

import com.sportsball.product.model.BallCategory;
import com.sportsball.product.model.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BallCategory category,
        BigDecimal price,
        String imageUrl
) {
    public static ProductResponse fromEntity(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getPrice(),
                product.getImageUrl()
        );
    }
}
