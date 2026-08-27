package com.skilldev.storefront.security;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * The same API as an OAuth2 resource server, active under the `jwt` profile.
 *
 * Run with --spring.profiles.active=jwt and the service stops accepting a
 * username and password and starts requiring a bearer token. Nothing in the
 * controllers or the service layer changes: authentication is a filter-chain
 * concern, and swapping the mechanism is a configuration edit.
 *
 * A symmetric HMAC key is used so the lab needs no authorisation server. In
 * production a resource server almost always validates an RS256 token against a
 * published JWKS - one property, issuer-uri - and Lesson 14 says so explicitly so
 * nobody ships the shared secret.
 */
@Configuration
@EnableMethodSecurity
@Profile("jwt")
public class JwtSecurityConfig {

    /**
     * The signing key. Must be at least 256 bits for HS256; Nimbus rejects a
     * shorter one at startup rather than silently weakening the signature.
     */
    static final SecretKey KEY = new SecretKeySpec(
            "storefront-lab-signing-key-not-for-production!".getBytes(StandardCharsets.UTF_8),
            "HmacSHA256");

    @Bean
    public SecurityFilterChain jwtFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/products", "/products/**").permitAll()
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/token").permitAll()
                .requestMatchers("/ws/**").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(authenticationConverter())))
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    /**
     * Maps the token's `roles` claim onto Spring Security authorities.
     *
     * By default Spring reads the `scope` claim and prefixes each value with
     * SCOPE_. This API authorises on roles, so the converter is retargeted at the
     * `roles` claim with the ROLE_ prefix - which is what makes the SAME
     * @PreAuthorize("hasRole('MANAGER')") on OrderService.cancel work unchanged
     * under both HTTP Basic and JWT.
     */
    private JwtAuthenticationConverter authenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(KEY).build();
    }

    /** Only present so the lab can mint a token without an authorisation server. */
    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(KEY));
    }
}
