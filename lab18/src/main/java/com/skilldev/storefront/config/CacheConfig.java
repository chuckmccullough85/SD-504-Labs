package com.skilldev.storefront.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Turns @Cacheable on CatalogService into a real cache (Lesson 18).
 *
 * This lives in its own class rather than on StorefrontApplication, and the
 * reason is worth a minute in class. @EnableCaching on the main application class
 * is loaded by EVERY slice test, and a slice like @WebMvcTest does not
 * auto-configure a CacheManager - so every controller test fails at context
 * startup with "no CacheResolver specified", pointing at caching code the test
 * was never interested in.
 *
 * Put cross-cutting @Enable annotations on a separate @Configuration and slices
 * stop dragging them in. This was found by running the tests, not by reading the
 * documentation.
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
