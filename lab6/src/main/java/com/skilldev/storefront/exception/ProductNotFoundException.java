package com.skilldev.storefront.exception;

/**
 * Thrown when a SKU does not name a product.
 *
 * Deliberately carries no HTTP vocabulary. The service layer knows that a product
 * is missing; deciding that "missing" means 404 is the web layer's job, and it is
 * made in exactly one place - GlobalExceptionHandler (Lesson 10). That separation
 * is what lets the same service back both the REST API and the SOAP endpoint in
 * Lesson 16 without either protocol leaking into it.
 */
public class ProductNotFoundException extends RuntimeException {

    private final String sku;

    public ProductNotFoundException(String sku) {
        super("No product with SKU " + sku);
        this.sku = sku;
    }

    public String getSku() {
        return sku;
    }
}
