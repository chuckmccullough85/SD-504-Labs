package com.skilldev.storefront.service;

import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.skilldev.storefront.domain.OrderEntity;
import com.skilldev.storefront.domain.OrderLineEntity;
import com.skilldev.storefront.domain.Product;
import com.skilldev.storefront.exception.OrderNotCancellableException;
import com.skilldev.storefront.exception.OrderNotFoundException;
import com.skilldev.storefront.exception.OutOfStockException;
import com.skilldev.storefront.repo.OrderRepository;
import com.skilldev.storefront.web.dto.OrderLineRequest;
import com.skilldev.storefront.web.dto.OrderRequest;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.security.access.prepost.PreAuthorize;  // method security
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Placing and retrieving orders.
 *
 * The write path is where the interesting HTTP semantics come from: a created
 * order needs an identifier before the response can carry a Location header
 * (Lesson 7), an out-of-stock SKU is a 409 rather than a 400 (Lesson 10), and a
 * retried POST must not create a second order (idempotency, Lesson 7).
 */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final CatalogService catalog;
    private final Clock clock;

    /**
     * Idempotency keys already seen, mapped to the order they created.
     *
     * In-memory on purpose: it is one HashMap, it makes the mechanism completely
     * visible in the lab, and Lesson 7 states plainly that a real deployment
     * needs this in a shared store or a second instance will happily create the
     * duplicate this map was added to prevent.
     */
    private final Map<String, String> idempotencyKeys = new ConcurrentHashMap<>();

    /**
     * Counts accepted orders. Registered here, surfaced in Lesson 19: a business
     * metric belongs next to the business operation, not in a reporting layer that
     * has to reconstruct what happened.
     */
    private final Counter ordersPlaced;

    public OrderService(OrderRepository orders, CatalogService catalog, Clock clock, MeterRegistry meters) {
        this.orders = orders;
        this.catalog = catalog;
        this.clock = clock;
        this.ordersPlaced = Counter.builder("store.orders.placed")
                .description("Orders accepted by the API")
                .register(meters);
    }

    /**
     * Place an order.
     *
     * @param idempotencyKey the client's Idempotency-Key header, or null. When a
     *                       key is replayed the original order is returned
     *                       unchanged instead of a second one being created.
     */
    @Transactional
    public OrderEntity place(OrderRequest request, String idempotencyKey) {
        if (idempotencyKey != null) {
            String existing = idempotencyKeys.get(idempotencyKey);
            if (existing != null) {
                return orders.findById(existing).orElseThrow(() -> new OrderNotFoundException(existing));
            }
        }

        OrderEntity order = new OrderEntity(UUID.randomUUID().toString(),
                                            request.customerEmail(),
                                            clock.instant());

        for (OrderLineRequest line : request.lines()) {
            Product product = catalog.findBySku(line.sku());
            if (!product.isInStock()) {
                throw new OutOfStockException(product.getSku());
            }
            order.addLine(new OrderLineEntity(product.getSku(), line.quantity(), product.getPrice()));
        }

        OrderEntity saved = orders.save(order);
        if (idempotencyKey != null) {
            idempotencyKeys.put(idempotencyKey, saved.getId());
        }
        ordersPlaced.increment();
        return saved;
    }

    @Transactional(readOnly = true)
    public OrderEntity find(String id) {
        return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    /**
     * Cancelling is restricted to managers.
     *
     * @PreAuthorize is Lesson 14's method-level authorisation: the rule sits on
     * the operation itself, so it holds no matter which controller, scheduled job
     * or SOAP endpoint reaches it. URL-based rules in the filter chain cannot make
     * that guarantee.
     */
    @Transactional
    @PreAuthorize("hasRole('MANAGER')")  // authorisation on the operation, not the URL
    public OrderEntity cancel(String id) {
        OrderEntity order = find(id);
        return switch (order.getStatus()) {  // a switch EXPRESSION, so the compiler demands every case
            case ACCEPTED -> order.markCancelled();
            case CANCELLED -> throw new OrderNotCancellableException(id, order.getStatus());
        };
    }
}
