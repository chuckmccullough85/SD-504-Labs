package com.skilldev.storefront.web;

import java.math.BigDecimal;
import java.util.List;

import com.skilldev.storefront.domain.Product;
import com.skilldev.storefront.exception.ProductNotFoundException;
import com.skilldev.storefront.service.CatalogService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The middle of the pyramid: a slice test.
 *
 * @WebMvcTest starts the web layer and NOTHING else - no database, no JPA, no
 * security filter chain beyond what the web slice needs. The service is replaced
 * by a mock, so what is under test is exactly the part this class is responsible
 * for: routing, binding, serialisation and status codes.
 *
 * Note @MockitoBean rather than the @MockBean every Boot 3 example uses.
 * @MockBean was deprecated in Boot 3.4 and REMOVED in Boot 4 - a slice test copied
 * from an older tutorial no longer compiles.
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CatalogService catalog;

    @Test
    @DisplayName("GET /products returns 200 and a JSON array")
    void listsProducts() throws Exception {
        when(catalog.findAll()).thenReturn(List.of(
                new Product("SD-1001", "Mechanical Keyboard", "Tenkeyless",
                            new BigDecimal("89.99"), true),
                new Product("SD-1002", "27-inch Monitor", "1440p IPS",
                            new BigDecimal("249.00"), true)));

        mvc.perform(get("/products").accept(MediaType.APPLICATION_JSON))
           .andExpect(status().isOk())
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
           .andExpect(jsonPath("$.length()").value(2))
           .andExpect(jsonPath("$[0].sku").value("SD-1001"))
           // 249.00, not 249.0 - this asserts MoneySerializer is actually applied.
           .andExpect(jsonPath("$[1].price").value(249.00));
    }

    @Test
    @DisplayName("GET /products/{sku} returns 200 and one product")
    void getsOneProduct() throws Exception {
        when(catalog.findBySku("SD-1001")).thenReturn(
                new Product("SD-1001", "Mechanical Keyboard", "Tenkeyless",
                            new BigDecimal("89.99"), true));

        mvc.perform(get("/products/SD-1001"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.sku").value("SD-1001"))
           .andExpect(jsonPath("$.inStock").value(true));
    }

    @Test
    @DisplayName("An unknown SKU returns 404 with an RFC 9457 Problem Details body")
    void unknownSkuIs404() throws Exception {
        when(catalog.findBySku(anyString())).thenThrow(new ProductNotFoundException("SD-9999"));

        mvc.perform(get("/products/SD-9999"))
           .andExpect(status().isNotFound())
           // The media type IS part of the contract: a client can tell a Problem
           // Details body from an application response without parsing it.
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
           .andExpect(jsonPath("$.title").value("Product not found"))
           .andExpect(jsonPath("$.status").value(404))
           .andExpect(jsonPath("$.sku").value("SD-9999"));
    }

    @Test
    @DisplayName("An Accept header we cannot satisfy is 406, not 500")
    void unsupportedMediaTypeIs406() throws Exception {
        // Regression test. Before GlobalExceptionHandler extended
        // ResponseEntityExceptionHandler, its catch-all Exception handler caught
        // HttpMediaTypeNotAcceptableException and reported content negotiation
        // failure as a server fault.
        mvc.perform(get("/products").accept(MediaType.APPLICATION_PDF))
           .andExpect(status().isNotAcceptable());
    }

    @Test
    @DisplayName("GET /products serves text/csv when the client asks for it")
    void servesCsv() throws Exception {
        when(catalog.findAll()).thenReturn(List.of(
                new Product("SD-1001", "Mechanical Keyboard", "Tenkeyless",
                            new BigDecimal("89.99"), true)));

        mvc.perform(get("/products").accept("text/csv"))
           .andExpect(status().isOk())
           .andExpect(content().string(org.hamcrest.Matchers.containsString("sku,name,price,inStock")))
           .andExpect(content().string(org.hamcrest.Matchers.containsString("SD-1001")));
    }
}
