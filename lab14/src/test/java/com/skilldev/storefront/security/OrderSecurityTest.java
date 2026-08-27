package com.skilldev.storefront.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import com.skilldev.storefront.domain.OrderStatus;
import com.skilldev.storefront.web.dto.OrderLineRequest;
import com.skilldev.storefront.web.dto.OrderRequest;
import com.skilldev.storefront.web.dto.OrderResponse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The security rules, asserted end to end.
 *
 * These live apart from StorefrontApiIntegrationTest deliberately. That class
 * tests what the API does; this one tests who is allowed to do it, and it only
 * makes sense once Lesson 13 has put a filter chain in place. Splitting them
 * keeps each suite meaningful at the point in the course where it arrives.
 *
 * Both tests here are regression tests as much as feature tests. The 401 proves
 * the write endpoints were never accidentally reopened, and the 403 proves that
 * an authorisation denial is still reported as a denial - it was briefly a 500,
 * because @RestControllerAdvice sees AccessDeniedException before the security
 * filter chain does. See AccessDeniedAdvice.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class OrderSecurityTest {

    @LocalServerPort
    private int port;

    private RestClient client() {
        return RestClient.create("http://localhost:" + port);
    }

    private static String basic(String user, String password) {
        return "Basic " + Base64.getEncoder()
                .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
    }

    private OrderRequest anOrder(String sku) {
        return new OrderRequest("buyer@example.com", List.of(new OrderLineRequest(sku, 1)));
    }

    @Test
    @DisplayName("Reads are public but POST /orders without credentials is 401")
    void ordersRequireAuthentication() {
        // The catalog stays open - if this assertion ever fails, the filter chain
        // has been tightened past what the Lesson 3 resource model promised.
        ResponseEntity<Void> read = client().get().uri("/products")
                .exchange((req, res) -> ResponseEntity.status(res.getStatusCode()).build());
        assertThat(read.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<Void> write = client().post().uri("/orders")
                .body(anOrder("SD-1001"))
                .exchange((req, res) -> ResponseEntity.status(res.getStatusCode()).build());
        assertThat(write.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("A CUSTOMER cancelling is 403 and a MANAGER cancelling is 200")
    void cancellingIsRestrictedToManagers() {
        OrderResponse order = client().post().uri("/orders")
                .header("Authorization", basic("alice", "password"))
                .body(anOrder("SD-1004")).retrieve().body(OrderResponse.class);

        ResponseEntity<Void> denied = client().post().uri("/orders/{id}/cancel", order.id())
                .header("Authorization", basic("alice", "password"))
                .exchange((req, res) -> ResponseEntity.status(res.getStatusCode()).build());
        assertThat(denied.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        OrderResponse cancelled = client().post().uri("/orders/{id}/cancel", order.id())
                .header("Authorization", basic("mgr", "password"))
                .retrieve().body(OrderResponse.class);
        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("Cancelling an already-cancelled order is 409, not a second 200")
    void cancellingTwiceIsAConflict() {
        // Before OrderStatus was an enum, the second cancel overwrote the same
        // String and answered 200 - telling the client it had just done something
        // it had not. The exhaustive switch in OrderService.cancel is what turned
        // that into a state the code has to have an answer for.
        OrderResponse order = client().post().uri("/orders")
                .header("Authorization", basic("alice", "password"))
                .body(anOrder("SD-1004")).retrieve().body(OrderResponse.class);

        OrderResponse first = client().post().uri("/orders/{id}/cancel", order.id())
                .header("Authorization", basic("mgr", "password"))
                .retrieve().body(OrderResponse.class);
        assertThat(first.status()).isEqualTo(OrderStatus.CANCELLED);

        ResponseEntity<Void> second = client().post().uri("/orders/{id}/cancel", order.id())
                .header("Authorization", basic("mgr", "password"))
                .exchange((req, res) -> ResponseEntity.status(res.getStatusCode()).build());
        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }
}
