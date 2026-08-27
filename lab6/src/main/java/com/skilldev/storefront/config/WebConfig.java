package com.skilldev.storefront.config;

import com.skilldev.storefront.web.csv.ProductCsvConverter;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registers the CSV converter alongside the ones Boot configures automatically.
 *
 * Note which method this is. Spring Framework 7 deprecated the older
 * extendMessageConverters(List) and configureMessageConverters(List) pair in
 * favour of this builder, and every tutorial written against Spring Boot 3 still
 * uses the List form. It compiles, with a deprecation warning, and it is marked
 * for removal - so a service written that way today already has a migration
 * waiting for it. Lesson 6 shows both, and explains why the builder replaced them:
 *
 *   addCustomConverter   adds to the defaults, which is almost always the intent
 *   disableDefaults      drops Jackson and the rest, deliberately and visibly
 *
 * The old List-based methods could not express that difference safely. Calling
 * configureMessageConverters(List) replaced the entire list, so forgetting to
 * re-add Jackson silently broke every JSON response in the application - and at
 * the point of writing it looked identical to the correct call.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
        builder.addCustomConverter(new ProductCsvConverter());
    }
}
