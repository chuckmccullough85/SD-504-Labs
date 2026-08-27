package com.skilldev.storefront.client;

/** Raised when a call to a remote store API fails. */
public class StoreClientException extends RuntimeException {

    public StoreClientException(String message) {
        super(message);
    }

    public StoreClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
