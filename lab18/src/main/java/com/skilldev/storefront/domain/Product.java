package com.skilldev.storefront.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * A product in the catalog, mapped to the `product` table.
 *
 * The SKU is the natural key and the public identifier, so it is the @Id - there
 * is no surrogate id to leak into URIs. GET /products/SD-1001 addresses this row
 * directly.
 *
 * Note what this class does NOT have: any Jackson annotation. Lesson 8 makes the
 * case that a persistence entity is a database concern and must not double as the
 * API contract, which is why ProductResponse exists as a separate record. Change
 * a column name here and no client notices; that is the point.
 */
@Entity
@Table(name = "product")
public class Product {

    @Id
    @Column(length = 16)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "in_stock", nullable = false)
    private boolean inStock;

    /** JPA requires a no-argument constructor. */
    protected Product() {
    }

    public Product(String sku, String name, String description, BigDecimal price, boolean inStock) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.price = price;
        this.inStock = inStock;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(boolean inStock) {
        this.inStock = inStock;
    }
}
