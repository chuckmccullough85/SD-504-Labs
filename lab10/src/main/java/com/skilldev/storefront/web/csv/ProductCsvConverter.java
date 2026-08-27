package com.skilldev.storefront.web.csv;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collection;

import com.skilldev.storefront.web.dto.ProductResponse;

import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractGenericHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;

/**
 * Serves products as text/csv.
 *
 * An HttpMessageConverter is the extension point behind every representation
 * Spring produces - Jackson's JSON support is one of these, registered by
 * auto-configuration. Writing one shows that content negotiation is not a fixed
 * menu of formats: the framework picks from whatever converters are on the list,
 * and this class adds a row to that list.
 *
 * Read support is deliberately absent. CSV has no agreed way to express nesting
 * or types, so accepting an order as CSV would mean inventing a private dialect.
 * A converter is allowed to be write-only, and this one says so by returning
 * false from canRead.
 */
public class ProductCsvConverter extends AbstractGenericHttpMessageConverter<Object> {

    public static final MediaType TEXT_CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    public ProductCsvConverter() {
        super(TEXT_CSV);
    }

    /** Single products and collections of them; nothing else. */
    @Override
    protected boolean supports(Class<?> clazz) {
        return ProductResponse.class.isAssignableFrom(clazz) || Collection.class.isAssignableFrom(clazz);
    }

    @Override
    public boolean canRead(Type type, Class<?> contextClass, MediaType mediaType) {
        return false;
    }

    @Override
    public Object read(Type type, Class<?> contextClass, HttpInputMessage inputMessage)
            throws HttpMessageNotReadableException {
        throw new HttpMessageNotReadableException("text/csv is write-only in this API", inputMessage);
    }

    @Override
    protected Object readInternal(Class<?> clazz, HttpInputMessage inputMessage)
            throws HttpMessageNotReadableException {
        throw new HttpMessageNotReadableException("text/csv is write-only in this API", inputMessage);
    }

    @Override
    protected void writeInternal(Object body, Type type, HttpOutputMessage outputMessage)
            throws IOException {
        Writer out = new OutputStreamWriter(outputMessage.getBody(), StandardCharsets.UTF_8);
        out.write("sku,name,price,inStock\n");
        if (body instanceof Collection<?> collection) {
            for (Object item : collection) {
                writeRow(out, (ProductResponse) item);
            }
        } else {
            writeRow(out, (ProductResponse) body);
        }
        out.flush();
    }

    /**
     * Quote the name, because a product description containing a comma would
     * otherwise shift every later column by one - a corruption no status code
     * reports and no client detects.
     */
    private void writeRow(Writer out, ProductResponse p) throws IOException {
        out.write(String.format("%s,\"%s\",%s,%s%n",
                p.sku(), p.name().replace("\"", "\"\""), p.price(), p.inStock()));
    }
}
