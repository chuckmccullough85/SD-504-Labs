package com.skilldev.storefront.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Typed configuration, bound from `store.*` in application.yml.
 *
 * This is the Lesson 2 alternative to scattering @Value("${...}") strings through
 * the codebase. One record, bound once, validated at startup: a typo in
 * application.yml fails the application before it serves a request, rather than
 * surfacing as a null three lessons later.
 */
@ConfigurationProperties(prefix = "store")
@Validated
public record StoreProperties(

        @NotBlank String name,

        @NotBlank String currency,

        /** Page size used by GET /products when the client does not ask for one. */
        @Min(1) int defaultPageSize
) {
}
