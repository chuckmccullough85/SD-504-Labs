package com.skilldev.storefront.service;

import java.math.BigDecimal;
import java.util.Optional;

import com.skilldev.storefront.domain.Product;
import com.skilldev.storefront.exception.ProductNotFoundException;
import com.skilldev.storefront.repo.ProductRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * The bottom of the test pyramid: no Spring context at all.
 *
 * CatalogService has one collaborator, so a mock replaces it and the test runs in
 * milliseconds. Lesson 12's argument is that this is where MOST tests belong -
 * loading an application context to check that "unknown SKU throws" is paying
 * seconds for an answer that costs microseconds.
 */
@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private ProductRepository products;

    @InjectMocks
    private CatalogService catalog;

    @Test
    @DisplayName("findBySku returns the product when the SKU exists")
    void findsKnownSku() {
        Product keyboard = new Product("SD-1001", "Mechanical Keyboard", "Tenkeyless",
                                       new BigDecimal("89.99"), true);
        when(products.findById("SD-1001")).thenReturn(Optional.of(keyboard));

        assertThat(catalog.findBySku("SD-1001").getName()).isEqualTo("Mechanical Keyboard");
    }

    @Test
    @DisplayName("findBySku throws ProductNotFoundException for an unknown SKU")
    void throwsForUnknownSku() {
        when(products.findById("SD-9999")).thenReturn(Optional.empty());

        // The service throws a DOMAIN exception. It does not return a 404, because
        // it does not know it is being called over HTTP - which is what lets the
        // SOAP endpoint reuse it in Lesson 16.
        assertThatThrownBy(() -> catalog.findBySku("SD-9999"))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("No product with SKU SD-9999");
    }
}
