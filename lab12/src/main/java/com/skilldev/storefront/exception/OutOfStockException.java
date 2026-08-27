package com.skilldev.storefront.exception;

/**
 * Thrown when an order line names a product that is not in stock.
 *
 * This is the case that earns a 409 Conflict in Lesson 10: the request was
 * well-formed and the SKU exists, so it is neither a 400 nor a 404 - the server
 * simply cannot satisfy it in the current state of the catalog.
 */
public class OutOfStockException extends RuntimeException {

    private final String sku;

    public OutOfStockException(String sku) {
        super("Product " + sku + " is out of stock");
        this.sku = sku;
    }

    public String getSku() {
        return sku;
    }
}
