package com.skilldev.storefront.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.skilldev.storefront.domain.OrderEntity;
import com.skilldev.storefront.domain.OrderStatus;
import com.skilldev.storefront.web.json.MoneySerializer;

/** The representation of an accepted order, returned by POST and GET /orders/{id}. */
public record OrderResponse(

        String id,

        String customerEmail,

        List<OrderLineResponse> lines,

        @JsonSerialize(using = MoneySerializer.class)
        BigDecimal total,

        /*
         * The enum, not a String. Jackson writes an enum as its constant name, so
         * the JSON is byte-for-byte what it was when this was a String - and the
         * OpenAPI document now advertises the allowed values instead of "string".
         */
        OrderStatus status,

        Instant placedAt
) {

    public static OrderResponse from(OrderEntity o) {
        return new OrderResponse(
                o.getId(),
                o.getCustomerEmail(),
                o.getLines().stream().map(OrderLineResponse::from).toList(),
                o.getTotal(),
                o.getStatus(),
                o.getPlacedAt());
    }
}
