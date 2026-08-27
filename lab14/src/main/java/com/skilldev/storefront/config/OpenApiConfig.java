package com.skilldev.storefront.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The published API contract.
 *
 * springdoc reads the controllers, the DTO records and the Bean Validation
 * constraints, and produces an OpenAPI 3 document at /v3/api-docs. This class
 * only supplies what cannot be inferred from code: what the API is for, who owns
 * it, and which version it is.
 *
 * That generated-from-code property is the whole argument of Lesson 11. A
 * hand-maintained API document is wrong within a fortnight, because nothing fails
 * when it drifts. This one cannot drift: rename a field and the document changes
 * in the same commit.
 *
 * The comparison with WSDL is worth making explicitly - it is the same idea a
 * generation apart. Both describe operations, types and constraints so a consumer
 * can generate a client. WSDL was the SOAP-era answer; OpenAPI is the REST-era
 * one. Lesson 15 has students read the WSDL this application also publishes and
 * decide which they would rather hand a partner team.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI storefrontOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Storefront API")
                        .version("1.0")
                        .description("""
                                Products and orders for the Skill Developers online store.

                                Errors are returned as RFC 9457 Problem Details. \
                                Reads are public; writes require authentication.""")
                        .contact(new Contact()
                                .name("Skill Developers")
                                .email("training@skilldev.example"))
                        .license(new License().name("Course material")));
    }
}
