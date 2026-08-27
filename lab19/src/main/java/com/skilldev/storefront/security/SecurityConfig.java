package com.skilldev.storefront.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * HTTP Basic authentication, and the authorisation rules for the API.
 *
 * The moment spring-boot-starter-security is on the classpath, EVERY endpoint
 * requires authentication and Boot prints a generated password at startup. That
 * default is the right one - a service is secure until someone deliberately opens
 * it - and this class is where that deliberate decision is written down.
 *
 * @EnableMethodSecurity switches on the @PreAuthorize annotations used in
 * OrderService (Lesson 14). Without it those annotations are silently ignored,
 * which is the single most dangerous failure mode in Spring Security: the code
 * looks protected and is not.
 */
@Configuration
@EnableMethodSecurity
@Profile("!jwt")
public class SecurityConfig {

    @Bean
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // The catalog is public: anyone may read products.
                .requestMatchers(HttpMethod.GET, "/products", "/products/**").permitAll()
                // Liveness must never require a credential, or the orchestrator
                // that probes it will report a healthy service as down.
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/ws/**").permitAll()
                // Everything else - orders, the remaining actuator endpoints - is closed.
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())
            /*
             * CSRF protection is disabled deliberately, not carelessly.
             *
             * CSRF attacks rely on a browser attaching an ambient credential
             * (a cookie) to a cross-site request. This API has no cookie session:
             * clients present a credential explicitly on every call. There is
             * nothing for a browser to attach, so there is nothing to forge.
             *
             * Leave it ENABLED the moment a session cookie enters the picture.
             */
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    /**
     * Two identities, in memory.
     *
     * In memory because the lesson is about the filter chain and the roles, and a
     * user table would add a schema migration to a lesson that is not about
     * schemas. Lesson 13's lab swaps this for a JDBC-backed store so students see
     * that only this bean changes.
     *
     * Note the role names carry no "ROLE_" prefix here and DO carry it in
     * hasRole() checks - Spring Security adds it. Getting this backwards produces
     * a 403 that looks exactly like a genuine authorisation failure.
     */
    @Bean
    public UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("alice")
                        .password(encoder.encode("password"))
                        .roles("CUSTOMER")
                        .build(),
                User.withUsername("mgr")
                        .password(encoder.encode("password"))
                        .roles("CUSTOMER", "MANAGER")
                        .build());
    }

    /**
     * Delegating encoder: hashes new passwords with bcrypt, and can still verify
     * anything previously stored under another algorithm. The stored form carries
     * its own {bcrypt} prefix, which is what makes a future migration possible
     * without asking every user to reset.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
