package com.skilldev.storefront.web.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.skilldev.storefront.domain.Product;
import com.skilldev.storefront.web.json.MoneySerializer;

/**
 * The public representation of a product - the API contract, in one file.
 *
 * A record is the right shape for this: it is immutable, Jackson can serialise it
 * with no annotations, and the component list IS the documented field list. What
 * a client sees is decided here and nowhere else.
 *
 * This is separate from the Product entity on purpose (Lesson 8). The entity
 * answers to the database; this answers to whoever wrote a client against it.
 * Renaming a column must not break a customer, and the only way to guarantee that
 * is for the two to be different types.
 */
public record ProductResponse(

        String sku,

        String name,

        String description,

        /**
         * Money is serialised through MoneySerializer so it always carries two
         * decimal places. Without it Jackson writes 249.0 for a price of 249.00,
         * and a client formatting the raw number shows "$249.0".
         */
        @JsonSerialize(using = MoneySerializer.class)
        BigDecimal price,

        boolean inStock
) {

    /** Map the entity to its representation. The only place that mapping exists. */
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getSku(), p.getName(), p.getDescription(),
                                   p.getPrice(), p.isInStock());
    }
}
