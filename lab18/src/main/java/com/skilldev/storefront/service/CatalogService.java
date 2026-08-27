package com.skilldev.storefront.service;

import java.util.List;

import com.skilldev.storefront.domain.Product;
import com.skilldev.storefront.exception.ProductNotFoundException;
import com.skilldev.storefront.repo.ProductRepository;

import org.springframework.cache.annotation.Cacheable;  // read-through cache
import org.springframework.data.domain.Page;  // pagination
import org.springframework.data.domain.Pageable;  // pagination
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reading the catalog.
 *
 * The service layer speaks products, not HTTP. It throws
 * ProductNotFoundException rather than returning a 404, because in Lesson 16 the
 * SOAP endpoint calls this same method and needs a SOAP fault out of the same
 * failure. A service that returned ResponseEntity could not be reused that way.
 */
@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final ProductRepository products;

    public CatalogService(ProductRepository products) {
        this.products = products;
    }

    public List<Product> findAll() {
        return products.findAll();
    }

    /**
     * Cached from Lesson 18. The catalog is read on every order line and changes
     * rarely, which is the exact shape of a cacheable read.
     */
    @Cacheable("products")  // the catalog is read far more often than it changes
    public Product findBySku(String sku) {
        return products.findById(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));
    }

    public Page<Product> findPage(Pageable pageable) {  // paged catalog reads
        return products.findAll(pageable);
    }
}
