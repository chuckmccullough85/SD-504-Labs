package com.skilldev.storefront.config;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * A bean the application owns, and a profile that changes it.
 *
 * Lesson 2 uses the Clock to make two abstract ideas concrete and observable.
 * First, that a @Bean method is how you take ownership of an object Spring will
 * inject everywhere. Second, that a profile selects between definitions without
 * touching the code that consumes them: OrderService asks for a Clock and never
 * learns which one it got.
 *
 * The payoff arrives in Lesson 12 - a fixed Clock is what lets a test assert on
 * an exact placedAt timestamp instead of "some time near now".
 */
@Configuration
public class CatalogConfig {

    /** The real clock, used whenever the demo profile is not active. */
    @Bean
    @Profile("!demo")
    public Clock storeClock() {
        return Clock.systemUTC();
    }

    /**
     * A frozen clock, active only under `--spring.profiles.active=demo`.
     * Every order placed under this profile is stamped 2026-01-02T03:04:05Z.
     */
    @Bean
    @Profile("demo")
    public Clock demoClock() {
        return Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);
    }
}
