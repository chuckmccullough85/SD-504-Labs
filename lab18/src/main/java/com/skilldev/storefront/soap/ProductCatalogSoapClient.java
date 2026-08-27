package com.skilldev.storefront.soap;

import com.skilldev.storefront.soap.gen.GetProductRequest;
import com.skilldev.storefront.soap.gen.GetProductResponse;

import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;

/**
 * Consuming a SOAP service from Spring Boot.
 *
 * This is the half of Lesson 16 that matters most in practice. Very few teams
 * are asked to publish new SOAP services; a great many are asked to call the ones
 * their organisation already runs, from a new Spring Boot service. The tool for
 * that is WebServiceTemplate, and it is deliberately shaped like RestTemplate.
 *
 * The marshaller is the only real configuration: it needs the package of the
 * generated classes so it can turn a GetProductRequest into XML and the reply
 * back into a GetProductResponse. There is no WSDL parsing at runtime - the
 * contract was consumed at BUILD time, by xjc.
 *
 * Written as a plain class with a static factory rather than a @Bean so the lab
 * can run it against a service that is not this one - which is the realistic
 * case, and what students do in the lab.
 */
public class ProductCatalogSoapClient {

    private final WebServiceTemplate template;

    public ProductCatalogSoapClient(String serviceUri) {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("com.skilldev.storefront.soap.gen");

        this.template = new WebServiceTemplate(marshaller);
        this.template.setDefaultUri(serviceUri);
    }

    public GetProductResponse getProduct(String sku) {
        GetProductRequest request = new GetProductRequest();
        request.setSku(sku);
        return (GetProductResponse) template.marshalSendAndReceive(request);
    }

    /**
     * Runnable from the command line in the Lesson 16 lab:
     *
     *   java -cp target/classes:... com.skilldev.storefront.soap.ProductCatalogSoapClient SD-1001
     */
    public static void main(String[] args) {
        String sku = args.length > 0 ? args[0] : "SD-1001";
        ProductCatalogSoapClient client =
                new ProductCatalogSoapClient("http://localhost:8080/ws");

        GetProductResponse response = client.getProduct(sku);
        System.out.println("SOAP getProduct(" + sku + ") ->");
        System.out.println("  sku     : " + response.getProduct().getSku());
        System.out.println("  name    : " + response.getProduct().getName());
        System.out.println("  price   : " + response.getProduct().getPrice());
        System.out.println("  inStock : " + response.getProduct().isInStock());
    }
}
