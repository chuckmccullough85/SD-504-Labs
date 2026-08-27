package com.skilldev.storefront.web.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * What a client sends to POST /orders.
 *
 * Every constraint here is enforced before a single line of OrderService runs
 * (Lesson 9). @Valid on the list is the one people forget: without it the
 * constraints on OrderLineRequest are never evaluated, and an order with a
 * quantity of -5 reaches the service layer looking perfectly valid.
 */
public record OrderRequest(

        @NotNull(message = "customerEmail is required")
        @Email(message = "must be a well-formed email address")
        String customerEmail,

        @NotEmpty(message = "an order must have at least one line")
        @Size(max = 20, message = "an order may not exceed {max} lines")
        @Valid
        List<OrderLineRequest> lines
) {
}
