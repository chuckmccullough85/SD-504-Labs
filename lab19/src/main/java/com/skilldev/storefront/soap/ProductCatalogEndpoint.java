package com.skilldev.storefront.soap;

import com.skilldev.storefront.service.CatalogService;
import com.skilldev.storefront.soap.gen.GetProductRequest;
import com.skilldev.storefront.soap.gen.GetProductResponse;
import com.skilldev.storefront.soap.gen.ListProductsRequest;
import com.skilldev.storefront.soap.gen.ListProductsResponse;
import com.skilldev.storefront.soap.gen.Product;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/**
 * The SOAP face of the product catalog.
 *
 * Compare this class with ProductController. They are the same shape - a
 * dispatch annotation, a parameter bound from the request, a returned object
 * serialised by the framework - and they call the SAME CatalogService. What
 * differs is only how a message is addressed:
 *
 *   REST   the URI and the HTTP method say what to do    GET /products/SD-1001
 *   SOAP   the payload's root element says what to do    <getProductRequest>
 *
 * That is the honest version of the comparison students are asked to make in
 * Lesson 20, and it is only honest because both are wired to one service.
 *
 * Note the two Product types in play: soap.gen.Product is generated from the XSD
 * and is the wire format, while domain.Product is the entity. Mapping between
 * them is done explicitly below - the same separation ProductResponse enforces
 * on the REST side.
 */
@Endpoint
public class ProductCatalogEndpoint {

    private static final String NS = "http://ws.storefront.skilldev.com/";

    private final CatalogService catalog;

    public ProductCatalogEndpoint(CatalogService catalog) {
        this.catalog = catalog;
    }

    /**
     * Routed by the ROOT ELEMENT of the payload, not by a URL. Every SOAP request
     * in this service arrives as a POST to the same /ws endpoint; @PayloadRoot is
     * what tells them apart.
     */
    @PayloadRoot(namespace = NS, localPart = "getProductRequest")
    @ResponsePayload
    public GetProductResponse getProduct(@RequestPayload GetProductRequest request) {
        GetProductResponse response = new GetProductResponse();
        response.setProduct(toSoap(catalog.findBySku(request.getSku())));
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "listProductsRequest")
    @ResponsePayload
    public ListProductsResponse listProducts(@RequestPayload ListProductsRequest request) {
        ListProductsResponse response = new ListProductsResponse();
        catalog.findAll().forEach(p -> response.getProduct().add(toSoap(p)));
        return response;
    }

    /** Entity to wire format. The one place the two Product types meet. */
    private Product toSoap(com.skilldev.storefront.domain.Product entity) {
        Product p = new Product();
        p.setSku(entity.getSku());
        p.setName(entity.getName());
        p.setDescription(entity.getDescription());
        p.setPrice(entity.getPrice());
        p.setInStock(entity.isInStock());
        return p;
    }
}
