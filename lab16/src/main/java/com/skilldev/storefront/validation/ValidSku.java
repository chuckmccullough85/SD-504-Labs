package com.skilldev.storefront.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.RECORD_COMPONENT;

/**
 * A SKU in this catalog is the two letters SD, a hyphen, and four digits.
 *
 * Written as a custom constraint rather than a bare @Pattern for the reason
 * Lesson 9 argues: the rule now has a name. It is declared once, it reads as
 * @ValidSku wherever it is used, and correcting the format in one file corrects
 * every endpoint that accepts a SKU.
 *
 * RECORD_COMPONENT is in the target list because the DTOs are records - without
 * it the annotation cannot be placed on OrderLineRequest.sku at all.
 */
@Documented
@Constraint(validatedBy = SkuValidator.class)
@Target({FIELD, PARAMETER, ANNOTATION_TYPE, RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSku {

    String message() default "must be a SKU of the form SD-0000";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
