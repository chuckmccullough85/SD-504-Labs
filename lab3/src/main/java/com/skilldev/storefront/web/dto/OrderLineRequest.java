package com.skilldev.storefront.web.dto;

import com.skilldev.storefront.validation.ValidSku;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** One requested line: which SKU, and how many. */
public record OrderLineRequest(

        @ValidSku
        String sku,

        @Min(value = 1, message = "quantity must be at least {value}")
        @Max(value = 99, message = "quantity may not exceed {value}")
        int quantity
) {
}
