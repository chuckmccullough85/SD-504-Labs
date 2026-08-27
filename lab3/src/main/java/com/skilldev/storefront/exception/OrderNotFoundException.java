package com.skilldev.storefront.exception;

/** Thrown when an order id does not name an order. Mapped to 404 in Lesson 10. */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String id) {
        super("No order with id " + id);
    }
}
