package com.skilldev.storefront.client;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;

import com.skilldev.storefront.web.dto.ProductResponse;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Calling the store API with RestClient - the imperative option.
 *
 * RestClient is the modern synchronous client in Spring Framework 6.1 and later.
 * It replaces RestTemplate, which is in maintenance and takes no new features.
 * The fluent shape is borrowed from WebClient without dragging in a reactive
 * stack, which matters for a blocking service like this one.
 *
 * TIMEOUTS ARE THE POINT OF THIS CLASS. A client with no timeout will, on the day
 * the far end stops answering, hold a request thread until the socket gives up -
 * which on some platforms is minutes. Enough of those and this service stops
 * answering too, which is how one slow dependency takes down three healthy
 * applications. The defaults are not safe; they are absent.
 */
public class StoreRestClient {

    private final RestClient http;

    public StoreRestClient(String baseUrl) {
        /*
         * Boot 4 note: this type was org.springframework.http.client
         * .ClientHttpRequestFactorySettings in Spring Boot 3. It is now
         * org.springframework.boot.http.client.HttpClientSettings. Boot 3 examples
         * fail to compile on the import line, not on the method calls.
         */
        HttpClientSettings settings = HttpClientSettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(2))
                .withReadTimeout(Duration.ofSeconds(5));

        this.http = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings))
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    // Translate a remote failure into a local exception that names
                    // the status. Swallowing it and returning null is how a 500
                    // from a dependency becomes a NullPointerException here, three
                    // stack frames from anything that explains it.
                    throw new StoreClientException(
                            "GET " + request.getURI() + " failed with " + response.getStatusCode());
                })
                .build();
    }

    public List<ProductResponse> listProducts() {
        return http.get()
                .uri("/products")
                .retrieve()
                .body(new ParameterizedTypeReference<List<ProductResponse>>() {});
    }

    public ProductResponse getProduct(String sku) {
        return http.get()
                .uri("/products/{sku}", sku)
                .retrieve()
                .body(ProductResponse.class);
    }

    /**
     * List the catalog, reporting what happened instead of throwing.
     *
     * The same call as listProducts(), with the three things that can happen
     * turned into a value. Lesson 17 uses this to compare a client that has
     * timeouts with one that does not: the interesting run is the one against a
     * service that never answers, and an exception in a stack trace is a worse
     * way to see that than a TimedOut you can print next to the others.
     */
    public CallOutcome probe() {
        Instant started = Instant.now();
        try {
            var products = listProducts();
            return new CallOutcome.Ok(products.size(), Duration.between(started, Instant.now()));
        } catch (ResourceAccessException timeout) {
            // The read timeout above fired. Without it, this call does not come
            // back at all - which is the whole point of the lab.
            return new CallOutcome.TimedOut(Duration.between(started, Instant.now()));
        } catch (StoreClientException failed) {
            return new CallOutcome.Failed(statusFrom(failed), failed.getMessage());
        }
    }

    /** Pull the status out of the message our own status handler wrote. */
    private static int statusFrom(StoreClientException ex) {
        var matcher = Pattern.compile("\\b(\\d{3})\\b").matcher(String.valueOf(ex.getMessage()));
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    /** Runnable in the Lesson 17 lab against a running service. */
    public static void main(String[] args) {
        var client = new StoreRestClient("http://localhost:8080");
        List<ProductResponse> products = client.listProducts();
        System.out.println("RestClient listProducts -> " + products.size() + " products");
        products.forEach(p -> System.out.println("  " + p.sku() + "  " + p.name() + "  " + p.price()));

        // The same call as a value, described by an exhaustive switch.
        System.out.println("probe() -> " + CallOutcome.describe(client.probe()));
    }
}
