package com.sportsball.inventory.config;

import com.sportsball.inventory.model.Inventory;
import com.sportsball.inventory.repository.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds starting stock levels on first startup only.
 * NOTE: productId values here (1-8) must line up with the auto-generated
 * IDs product-service assigns to its seed data -- see product-service's
 * DataSeeder for the matching insertion order. "Table Tennis Balls" is
 * deliberately seeded with low stock (5) so the out-of-stock flow is easy
 * to trigger for testing: just order 6 or more.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final InventoryRepository inventoryRepository;

    public DataSeeder(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public void run(String... args) {
        if (inventoryRepository.count() > 0) {
            return;
        }

        List<Inventory> seed = List.of(
                new Inventory(1L, "Pro Match Soccer Ball", 50),
                new Inventory(2L, "Championship Tennis Balls (3-pack)", 100),
                new Inventory(3L, "Indoor/Outdoor Basketball", 40),
                new Inventory(4L, "Tournament Volleyball", 35),
                new Inventory(5L, "Official League Baseball", 60),
                new Inventory(6L, "Premium Golf Balls (12-pack)", 45),
                new Inventory(7L, "Match Rugby Ball", 25),
                new Inventory(8L, "Table Tennis Balls (6-pack)", 5)
        );

        inventoryRepository.saveAll(seed);
    }
}
