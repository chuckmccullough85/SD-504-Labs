package com.skilldev.storefront.web;

import java.net.URI;

import com.skilldev.storefront.service.OrderService;
import com.skilldev.storefront.web.dto.OrderRequest;
import com.skilldev.storefront.web.dto.OrderResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * The order resource: the write side of the store.
 *
 * Three things here are the substance of Lesson 7, and none of them are Spring-
 * specific - they are HTTP:
 *
 *   201, not 200      the response reports that a new resource now exists
 *   Location          where it exists, so the client never has to construct a URI
 *   Idempotency-Key   so a retried POST returns the first order instead of a second
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    /**
     * Place an order.
     *
     * @Valid is what runs every constraint on OrderRequest before this method
     * body executes. Without it the annotations on the record are inert
     * decoration - a point Lesson 9 proves by deleting it and watching a negative
     * quantity sail through.
     *
     * ResponseEntity is used rather than a bare return value because this method
     * must set a status and a header, not just a body.
     */
    @PostMapping
    public ResponseEntity<OrderResponse> place(
            @Valid @RequestBody OrderRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {

        OrderResponse created = OrderResponse.from(orders.place(request, idempotencyKey));

        // Built from the current request rather than hardcoded, so the URI stays
        // correct behind a proxy or under a different context path.
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    /** Retrieve an order - the URI that POST just handed back in Location. */
    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable String id) {
        return OrderResponse.from(orders.find(id));
    }

    /** Cancel an order. Requires the MANAGER role; see OrderService.cancel. */
    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable String id) {
        return OrderResponse.from(orders.cancel(id));
    }
}
