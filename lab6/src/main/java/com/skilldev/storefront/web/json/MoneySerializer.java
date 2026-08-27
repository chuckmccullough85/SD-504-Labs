package com.skilldev.storefront.web.json;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

/**
 * Writes a BigDecimal as a number with exactly two decimal places.
 *
 * Jackson's default drops trailing zeros, so a price stored as 249.00 goes onto
 * the wire as 249.0 and a currency of 200 as 200. Neither is wrong as a number
 * and both are wrong as money, because every client then has to re-format it and
 * they will not all agree.
 *
 * Lesson 5 uses this as the worked example of a custom serializer: the domain
 * type is unchanged, and only the representation is adjusted.
 */
public class MoneySerializer extends JsonSerializer<BigDecimal> {

    @Override
    public void serialize(BigDecimal value, JsonGenerator gen, SerializerProvider serializers)
            throws IOException {
        gen.writeNumber(value.setScale(2, RoundingMode.HALF_UP));
    }
}
