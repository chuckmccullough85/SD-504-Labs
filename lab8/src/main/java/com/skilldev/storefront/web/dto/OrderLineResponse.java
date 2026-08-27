package com.skilldev.storefront.web.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.skilldev.storefront.domain.OrderLineEntity;
import com.skilldev.storefront.web.json.MoneySerializer;

/** One line of an accepted order, including the price captured at order time. */
public record OrderLineResponse(

        String sku,

        int quantity,

        @JsonSerialize(using = MoneySerializer.class)
        BigDecimal unitPrice,

        @JsonSerialize(using = MoneySerializer.class)
        BigDecimal lineTotal
) {

    public static OrderLineResponse from(OrderLineEntity l) {
        return new OrderLineResponse(l.getSku(), l.getQuantity(), l.getUnitPrice(), l.lineTotal());
    }
}
