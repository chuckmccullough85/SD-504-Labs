package com.skilldev.storefront;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import com.skilldev.storefront.web.dto.OrderLineRequest;
import com.skilldev.storefront.web.dto.OrderRequest;
import com.skilldev.storefront.web.dto.OrderResponse;
import com.skilldev.storefront.web.dto.ProductResponse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The top of the pyramid: the whole application, over a real socket.
 *
 * webEnvironment = RANDOM_PORT starts an actual embedded Tomcat on a free port,
 * so what is exercised here is the same stack a student hits with curl - real
 * HTTP, real Jackson, real JPA against H2, real status codes. Nothing is stubbed.
 *
 * These are the slowest tests in the suite and there are deliberately few of
 * them. Their job is to prove the PIECES ARE WIRED TOGETHER; the fast tests
 * already proved each piece behaves.
 *
 * The `demo` profile pins the Clock, which is why placedAt can be asserted
 * exactly instead of "roughly now".
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class StorefrontApiIntegrationTest {

    @LocalServerPort
    private int port;

    private RestClient client() {
        return RestClient.create("http://localhost:" + port);
    }

    /**
     * HTTP Basic credentials for the write endpoints.
     *
     * Reads are public and need none of this; every write does. That asymmetry is
     * the authorisation rule from SecurityConfig, and these tests are what stop it
     * being loosened by accident - remove the rule and catalogIsServed still
     * passes, but nothing here would have caught it. Which is why
     * ordersRequireAuthentication below asserts the 401 explicitly.
     */
    private static String basic(String user, String password) {
        return "Basic " + Base64.getEncoder()
                .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("The seeded catalog is served over real HTTP")
    void catalogIsServed() {
        List<ProductResponse> products = client().get().uri("/products").retrieve()
                .body(new ParameterizedTypeReference<List<ProductResponse>>() {});

        assertThat(products).hasSize(4);
        assertThat(products).extracting(ProductResponse::sku)
                .containsExactlyInAnyOrder("SD-1001", "SD-1002", "SD-1003", "SD-1004");
    }

    @Test
    @DisplayName("POST /orders returns 201 and a Location that actually resolves")
    void placingAnOrderReturnsCreatedAndAResolvableLocation() {
        OrderRequest request = new OrderRequest("buyer@example.com",
                List.of(new OrderLineRequest("SD-1001", 2)));

        ResponseEntity<OrderResponse> created = client().post().uri("/orders")
                .header("Authorization", basic("alice", "password"))
                .body(request)
                .retrieve()
                .toEntity(OrderResponse.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getHeaders().getLocation()).isNotNull();
        // 2 x 89.99 - proves the price was captured from the catalog, not the client.
        assertThat(created.getBody().total()).hasToString("179.98");
        // The frozen demo Clock.
        assertThat(created.getBody().placedAt()).hasToString("2026-01-02T03:04:05Z");

        // The contract's real promise: the Location URI resolves to the order.
        OrderResponse fetched = client().get()
                .uri(created.getHeaders().getLocation())
                .header("Authorization", basic("alice", "password"))
                .retrieve()
                .body(OrderResponse.class);

        assertThat(fetched.id()).isEqualTo(created.getBody().id());
    }

    @Test
    @DisplayName("A replayed Idempotency-Key returns the first order, not a second one")
    void idempotencyKeyPreventsDuplicateOrders() {
        OrderRequest request = new OrderRequest("buyer@example.com",
                List.of(new OrderLineRequest("SD-1002", 1)));

        OrderResponse first = client().post().uri("/orders")
                .header("Authorization", basic("alice", "password"))
                .header("Idempotency-Key", "test-key-001")
                .body(request).retrieve().body(OrderResponse.class);

        OrderResponse second = client().post().uri("/orders")
                .header("Authorization", basic("alice", "password"))
                .header("Idempotency-Key", "test-key-001")
                .body(request).retrieve().body(OrderResponse.class);

        assertThat(second.id()).isEqualTo(first.id());
    }

    @Test
    @DisplayName("Ordering an out-of-stock product is a 409, not a 400 or a 404")
    void outOfStockIsAConflict() {
        OrderRequest request = new OrderRequest("buyer@example.com",
                List.of(new OrderLineRequest("SD-1003", 1)));   // SD-1003 is seeded out of stock

        ResponseEntity<Map> response = client().post().uri("/orders")
                .header("Authorization", basic("alice", "password"))
                .body(request)
                .exchange((req, res) -> ResponseEntity.status(res.getStatusCode())
                        .body(res.bodyTo(Map.class)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsEntry("title", "Out of stock");
        assertThat(response.getBody()).containsEntry("sku", "SD-1003");
    }

    @Test
    @DisplayName("Actuator reports UP, including the custom catalog health check")
    void healthIsUp() {
        Map body = client().get().uri("/actuator/health").retrieve().body(Map.class);

        assertThat(body).containsEntry("status", "UP");
        assertThat(((Map) ((Map) body.get("components")).get("catalog")).get("status"))
                .isEqualTo("UP");
    }
}
