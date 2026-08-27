package com.skilldev.storefront.web;

import java.util.List;

import com.skilldev.storefront.service.CatalogService;
import com.skilldev.storefront.web.dto.ProductResponse;

import org.springframework.data.domain.Page;  // pagination
import org.springframework.data.domain.PageRequest;  // pagination
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;  // page/size parameters
import org.springframework.web.bind.annotation.RestController;

/**
 * The product resource: two safe reads over the catalog.
 *
 * @RestController is @Controller plus @ResponseBody, so a returned object is
 * serialised into the response body rather than resolved as a view name. That one
 * substitution is most of what separates a REST controller from the MVC
 * controllers this framework was originally written for.
 *
 * Both methods are GETs because reading the catalog is safe and idempotent
 * (Lesson 3). That is not a style preference: it is what lets a browser, a proxy
 * and a CDN cache and retry these calls without asking anyone's permission.
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final CatalogService catalog;

    public ProductController(CatalogService catalog) {
        this.catalog = catalog;
    }

    /**
     * The whole catalog.
     *
     * Lesson 6 adds text/csv to the produces list, and the same method starts
     * serving three media types with no change to its body - the converter
     * chosen by content negotiation does the work.
     */
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE,
                            MediaType.APPLICATION_XML_VALUE,
                            "text/csv"})
    public List<ProductResponse> list() {
        return catalog.findAll().stream().map(ProductResponse::from).toList();
    }

    /**
     * One product, addressed by its SKU.
     *
     * There is no null check and no 404 in this method. An unknown SKU makes
     * CatalogService throw, and GlobalExceptionHandler turns that into a 404 with
     * a Problem Details body (Lesson 10). Keeping the happy path free of error
     * handling is the whole argument for centralising it.
     */
    @GetMapping(value = "/{sku}",
                produces = {MediaType.APPLICATION_JSON_VALUE,
                            MediaType.APPLICATION_XML_VALUE})
    public ProductResponse get(@PathVariable String sku) {
        return ProductResponse.from(catalog.findBySku(sku));
    }

    /**
     * A paged view of the catalog, added in Lesson 18.
     *
     * An endpoint that returns every row is a problem that only appears in
     * production, when "every row" stops being four. Paging is the fix, and it is
     * a contract change - which is why it arrives as a new endpoint rather than
     * silently truncating the existing one.
     */
    @GetMapping(value = "/paged", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<ProductResponse> paged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {
        return catalog.findPage(PageRequest.of(page, size)).map(ProductResponse::from);
    }
}
