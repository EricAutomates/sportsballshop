package com.sportsball.inventory.dto;

import com.sportsball.inventory.model.Inventory;

public record InventoryResponse(
        Long productId,
        String productName,
        Integer quantityAvailable
) {
    public static InventoryResponse fromEntity(Inventory inventory) {
        return new InventoryResponse(
                inventory.getProductId(),
                inventory.getProductName(),
                inventory.getQuantityAvailable()
        );
    }
}
