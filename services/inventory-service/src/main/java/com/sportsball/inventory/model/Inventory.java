package com.sportsball.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Keyed directly by the product-service product ID. This is the
 * inventory-service's own local view of "how many of product X are in
 * stock" -- there is no cross-database foreign key, just a shared
 * identifier convention between the two services.
 */
@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    private Long productId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer quantityAvailable;

    @Version
    private Long version;

    public Inventory() {
    }

    public Inventory(Long productId, String productName, Integer quantityAvailable) {
        this.productId = productId;
        this.productName = productName;
        this.quantityAvailable = quantityAvailable;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantityAvailable() {
        return quantityAvailable;
    }

    public void setQuantityAvailable(Integer quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }

    public Long getVersion() {
        return version;
    }
}
