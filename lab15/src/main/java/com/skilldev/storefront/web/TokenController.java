package com.skilldev.storefront.web;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mints a token so the Lesson 14 lab can be done without an authorisation server.
 *
 * This endpoint is NOT part of the API and would never exist in a real service -
 * a resource server validates tokens, it does not issue them. It is here so a
 * student can run one curl command, get a bearer token, and see authorisation
 * work end to end on a laptop with no Keycloak, no Okta and no network.
 *
 * It is confined to the `jwt` profile precisely so it cannot be started by
 * accident, and Lesson 14 makes students say out loud what would have to replace
 * it in production.
 */
@RestController
@Profile("jwt")
public class TokenController {

    private final JwtEncoder encoder;

    public TokenController(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    @PostMapping("/token")
    public Map<String, Object> token(@RequestParam String subject,
                                     @RequestParam(defaultValue = "CUSTOMER") List<String> roles) {

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("https://storefront.lab")
                .issuedAt(now)
                .expiresAt(now.plus(30, ChronoUnit.MINUTES))
                .subject(subject)
                .claim("roles", roles)
                .build();

        /*
         * The JwsHeader is not optional here.
         *
         * NimbusJwtEncoder defaults to RS256, and this lab signs with a symmetric
         * HMAC key. Encoding without saying so fails at runtime with "Failed to
         * select a JWK signing key" - which reads like a key configuration problem
         * and is actually an algorithm mismatch. Say HS256 explicitly.
         */
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String value = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return Map.of("access_token", value, "token_type", "Bearer", "expires_in", 1800);
    }
}
