package com.sportsball.product.config;

import com.sportsball.product.model.BallCategory;
import com.sportsball.product.model.Product;
import com.sportsball.product.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds the catalog with sample sports balls on first startup only.
 * NOTE: insertion order here must match the seed order in the
 * inventory-service DataSeeder so that auto-generated product IDs
 * line up with inventory records across the two independent databases.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        List<Product> seed = List.of(
                new Product("Pro Match Soccer Ball", "FIFA-quality size 5 soccer ball for match play.",
                        BallCategory.SOCCER, new BigDecimal("29.99"), null),
                new Product("Championship Tennis Balls (3-pack)", "Pressurized felt tennis balls for tournament play.",
                        BallCategory.TENNIS, new BigDecimal("8.99"), null),
                new Product("Indoor/Outdoor Basketball", "Composite leather basketball, size 7.",
                        BallCategory.BASKETBALL, new BigDecimal("24.99"), null),
                new Product("Tournament Volleyball", "Soft-touch volleyball approved for indoor competition.",
                        BallCategory.VOLLEYBALL, new BigDecimal("22.50"), null),
                new Product("Official League Baseball", "Regulation leather-covered baseball.",
                        BallCategory.BASEBALL, new BigDecimal("12.99"), null),
                new Product("Premium Golf Balls (12-pack)", "Low-compression golf balls for maximum distance.",
                        BallCategory.GOLF, new BigDecimal("19.99"), null),
                new Product("Match Rugby Ball", "Grippy synthetic rugby ball, size 5.",
                        BallCategory.RUGBY, new BigDecimal("27.50"), null),
                new Product("Table Tennis Balls (6-pack)", "3-star competition table tennis balls, 40mm.",
                        BallCategory.TABLE_TENNIS, new BigDecimal("6.99"), null)
        );

        productRepository.saveAll(seed);
    }
}
