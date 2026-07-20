package com.sportsball.inventory.controller;

import com.sportsball.inventory.dto.InventoryResponse;
import com.sportsball.inventory.dto.InventoryUpdateRequest;
import com.sportsball.inventory.exception.ResourceNotFoundException;
import com.sportsball.inventory.model.Inventory;
import com.sportsball.inventory.repository.InventoryRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    public InventoryController(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @GetMapping
    public List<InventoryResponse> getAll() {
        return inventoryRepository.findAll().stream().map(InventoryResponse::fromEntity).toList();
    }

    @GetMapping("/{productId}")
    public InventoryResponse getOne(@PathVariable Long productId) {
        Inventory inventory = inventoryRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("No inventory record for product: " + productId));
        return InventoryResponse.fromEntity(inventory);
    }

    /** Admin/testing endpoint to restock or adjust available quantity directly. */
    @PutMapping("/{productId}")
    public InventoryResponse update(@PathVariable Long productId, @Valid @RequestBody InventoryUpdateRequest request) {
        Inventory inventory = inventoryRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("No inventory record for product: " + productId));
        inventory.setQuantityAvailable(request.quantityAvailable());
        return InventoryResponse.fromEntity(inventoryRepository.save(inventory));
    }
}
