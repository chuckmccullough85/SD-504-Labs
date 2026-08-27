package com.skilldev.storefront.repo;

import java.util.Optional;

import com.skilldev.storefront.domain.Product;

import org.springframework.data.domain.Page;  // pagination
import org.springframework.data.domain.Pageable;  // pagination
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * The catalog, as a Spring Data repository.
 *
 * There is no implementation class anywhere in this project. Spring Data writes
 * one at startup from the interface: findById, findAll, save and the rest come
 * from JpaRepository, and any method whose NAME follows the query-derivation
 * rules - findByInStockTrue below - is turned into a query without a body.
 *
 * Lesson 8 proves this by turning on SQL logging and reading the statement Spring
 * Data generated for a method nobody wrote.
 */
public interface ProductRepository extends JpaRepository<Product, String> {

    /** Derived query: SELECT ... FROM product WHERE in_stock = true. */
    java.util.List<Product> findByInStockTrue();

    Optional<Product> findBySkuIgnoreCase(String sku);

    Page<Product> findByInStockTrue(Pageable pageable);  // paged variant
}
