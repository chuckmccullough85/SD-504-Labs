package com.skilldev.storefront.observability;

import com.skilldev.storefront.repo.ProductRepository;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * A health check that means something.
 *
 * Boot's built-in checks answer "is the process up and can it reach the
 * database". Neither notices a catalog that started empty because a migration
 * silently failed - the service answers every request, with nothing in it.
 *
 * The name matters: a bean called catalogHealthIndicator appears under the key
 * "catalog" in /actuator/health. Lesson 19 has students break it deliberately and
 * watch the top-level status flip to DOWN, because a health endpoint nobody has
 * ever seen fail is a health endpoint nobody should trust.
 */
@Component
public class CatalogHealthIndicator implements HealthIndicator {

    private final ProductRepository products;

    public CatalogHealthIndicator(ProductRepository products) {
        this.products = products;
    }

    @Override
    public Health health() {
        long count = products.count();
        if (count == 0) {
            return Health.down()
                    .withDetail("products", 0)
                    .withDetail("reason", "the catalog is empty")
                    .build();
        }
        return Health.up().withDetail("products", count).build();
    }
}
