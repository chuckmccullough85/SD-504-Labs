package com.skilldev.storefront.exception;

import com.skilldev.storefront.domain.OrderStatus;

/**
 * Thrown when an order cannot move to CANCELLED from the state it is in.
 *
 * The same 409 Conflict reasoning as OutOfStockException: the caller is
 * authenticated, authorised and asking for something well-formed about an order
 * that really exists - so 400 and 404 would both be lies. The order is simply
 * not in a state where cancelling means anything.
 *
 * Before Lesson 13 this case did not exist, because cancelling was a String
 * assignment that could not fail. Cancelling an already-cancelled order returned
 * 200 and changed nothing, which told the client the opposite of the truth.
 */
public class OrderNotCancellableException extends RuntimeException {

    private final String orderId;
    private final OrderStatus status;

    public OrderNotCancellableException(String orderId, OrderStatus status) {
        super("Order " + orderId + " is " + status + " and cannot be cancelled");
        this.orderId = orderId;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
