package com.sportsball.product.controller;

import com.sportsball.product.dto.ProductRequest;
import com.sportsball.product.dto.ProductResponse;
import com.sportsball.product.exception.ResourceNotFoundException;
import com.sportsball.product.model.BallCategory;
import com.sportsball.product.model.Product;
import com.sportsball.product.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<ProductResponse> getAllProducts(@RequestParam(required = false) BallCategory category) {
        List<Product> products = (category == null)
                ? productRepository.findAll()
                : productRepository.findByCategory(category);
        return products.stream().map(ProductResponse::fromEntity).toList();
    }

    @GetMapping("/categories")
    public List<BallCategory> getCategories() {
        return List.of(BallCategory.values());
    }

    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        return ProductResponse.fromEntity(product);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request) {
        Product product = new Product(
                request.name(),
                request.description(),
                request.category(),
                request.price(),
                request.imageUrl()
        );
        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        product.setName(request.name());
        product.setDescription(request.description());
        product.setCategory(request.category());
        product.setPrice(request.price());
        product.setImageUrl(request.imageUrl());
        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found: " + id);
        }
        productRepository.deleteById(id);
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> exists(@PathVariable Long id) {
        return ResponseEntity.ok(productRepository.existsById(id));
    }
}
