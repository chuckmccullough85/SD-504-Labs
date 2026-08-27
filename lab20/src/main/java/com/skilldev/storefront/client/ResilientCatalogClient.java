package com.skilldev.storefront.client;

import java.time.Duration;
import java.util.List;

import com.skilldev.storefront.web.dto.ProductResponse;

import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;

/**
 * A client that retries, with backoff.
 *
 * RetryTemplate and RetryPolicy are new in Spring Framework 7 and live in
 * spring-core, so this needs no extra dependency - the separate spring-retry
 * project that every Boot 3 example reaches for is no longer required.
 *
 * Two rules decide whether retrying is correct, and Lesson 18 spends its time on
 * these rather than on the API:
 *
 *   1. Only retry what might succeed next time. A 503 or a timeout, yes. A 400,
 *      never - the request was wrong and will be wrong again, so a retry just
 *      multiplies the damage.
 *   2. Only retry what is idempotent. Re-issuing a GET is free. Re-issuing the
 *      POST that places an order creates a second order unless the server
 *      honours an Idempotency-Key, which is exactly why Lesson 7 built one.
 *
 * The backoff multiplier is what keeps a retry from becoming an attack: three
 * clients retrying a struggling service every 50ms will finish it off.
 */
public class ResilientCatalogClient {

    private final StoreRestClient delegate;
    private final RetryTemplate retries;

    public ResilientCatalogClient(String baseUrl) {
        this.delegate = new StoreRestClient(baseUrl);

        RetryPolicy policy = RetryPolicy.builder()
                .maxRetries(3)
                .delay(Duration.ofMillis(200))
                .multiplier(2.0)               // 200ms, 400ms, 800ms
                .maxDelay(Duration.ofSeconds(2))
                .jitter(Duration.ofMillis(50)) // so N clients do not retry in lockstep
                .includes(StoreClientException.class)
                .build();

        this.retries = new RetryTemplate(policy);
    }

    /** Safe to retry: reading the catalog has no side effects. */
    public List<ProductResponse> listProducts() {
        return retries.invoke(delegate::listProducts);
    }
}
