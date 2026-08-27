package com.skilldev.storefront.client;

import java.util.List;

import com.skilldev.storefront.web.dto.ProductResponse;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * The store API as a Java interface - a declarative HTTP client.
 *
 * There is no implementation of this interface in the project. Spring generates
 * a proxy from the annotations, the same trick Spring Data uses for repositories.
 * The gain is not brevity; it is that the remote contract becomes a TYPE. A
 * change to the API breaks compilation here rather than surfacing as a
 * ClassCastException in production.
 *
 * Lesson 17 contrasts the three approaches in this package:
 *
 *   RestClient        imperative, full control of the exchange   (StoreRestClient)
 *   HTTP interface    declarative, the contract as a type        (this class)
 *   WebServiceTemplate  the SOAP equivalent                      (ProductCatalogSoapClient)
 */
@HttpExchange("/products")
public interface StoreApiClient {

    @GetExchange
    List<ProductResponse> listProducts();

    @GetExchange("/{sku}")
    ProductResponse getProduct(@PathVariable String sku);
}
