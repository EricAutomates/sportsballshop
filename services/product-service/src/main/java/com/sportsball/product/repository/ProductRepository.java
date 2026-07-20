package com.sportsball.product.repository;

import com.sportsball.product.model.BallCategory;
import com.sportsball.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(BallCategory category);
}
