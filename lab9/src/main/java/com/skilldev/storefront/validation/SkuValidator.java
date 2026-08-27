package com.skilldev.storefront.validation;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * The rule behind @ValidSku.
 *
 * Null is treated as valid here, which surprises people. It is the Bean
 * Validation convention: a constraint states one rule and one rule only, and
 * "must be present" is @NotNull's rule. Combining them in one validator would
 * mean every optional SKU field silently became mandatory.
 */
public class SkuValidator implements ConstraintValidator<ValidSku, String> {

    private static final Pattern SKU = Pattern.compile("SD-\\d{4}");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || SKU.matcher(value).matches();
    }
}
