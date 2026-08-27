package com.skilldev.storefront.web;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import com.skilldev.storefront.exception.OrderNotCancellableException;
import com.skilldev.storefront.exception.OrderNotFoundException;
import com.skilldev.storefront.exception.OutOfStockException;
import com.skilldev.storefront.exception.ProductNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Every error response the API produces, in one class.
 *
 * The bodies are RFC 9457 Problem Details - the IETF standard for HTTP error
 * bodies, and a first-class type in Spring since Framework 6. Using it means a
 * client can parse errors from this API the same way it parses errors from any
 * other, instead of learning our private {"error": "..."} shape.
 *
 * The status codes are the contract (Lesson 10):
 *
 *   400  the request is malformed or violates a constraint
 *   403  authenticated, but not allowed to do this - see AccessDeniedAdvice
 *   404  the URI does not name anything
 *   406  we cannot produce any media type the client will accept
 *   409  the request is valid but conflicts with the current state
 *   500  we broke; the client can retry and should be told nothing else
 *
 * WHY THIS CLASS EXTENDS ResponseEntityExceptionHandler
 * -----------------------------------------------------
 * The first version of this class did not, and had a catch-all
 * @ExceptionHandler(Exception.class) as its safety net. That handler is wider
 * than it looks: Spring MVC signals content negotiation failure by THROWING
 * HttpMediaTypeNotAcceptableException, so an Accept header the API cannot satisfy
 * was caught by the safety net and reported as 500 instead of 406. The bug was
 * invisible in code review and obvious the moment someone asked for a PDF.
 *
 * Extending ResponseEntityExceptionHandler installs Spring's own handlers for
 * that whole family - 405, 406, 415, malformed JSON - each with the right status
 * and a Problem Details body. The safety net then only catches what is genuinely
 * unexpected. See Lesson 10.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final URI TYPE_NOT_FOUND = URI.create("https://skilldev.example/problems/not-found");
    private static final URI TYPE_VALIDATION = URI.create("https://skilldev.example/problems/validation-failed");
    private static final URI TYPE_CONFLICT = URI.create("https://skilldev.example/problems/conflict");
    private static final URI TYPE_INTERNAL = URI.create("https://skilldev.example/problems/internal-error");

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail productNotFound(ProductNotFoundException ex) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        p.setTitle("Product not found");
        p.setType(TYPE_NOT_FOUND);
        p.setProperty("sku", ex.getSku());
        return p;
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail orderNotFound(OrderNotFoundException ex) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        p.setTitle("Order not found");
        p.setType(TYPE_NOT_FOUND);
        return p;
    }

    /**
     * A well-formed request the server cannot satisfy right now.
     *
     * This is the distinction worth labouring in class: the client did nothing
     * wrong, so 400 would be a lie, and the SKU exists, so 404 would be too.
     */
    @ExceptionHandler(OutOfStockException.class)
    public ProblemDetail outOfStock(OutOfStockException ex) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        p.setTitle("Out of stock");
        p.setType(TYPE_CONFLICT);
        p.setProperty("sku", ex.getSku());
        return p;
    }

    /**
     * Cancelling an order that is not in a cancellable state.
     *
     * Same 409 as out-of-stock, and for the same reason: nothing about the request
     * was wrong. The `status` property tells the client what state blocked it, so a
     * UI can say "already cancelled" instead of "something went wrong".
     */
    @ExceptionHandler(OrderNotCancellableException.class)
    public ProblemDetail notCancellable(OrderNotCancellableException ex) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        p.setTitle("Order not cancellable");
        p.setType(TYPE_CONFLICT);
        p.setProperty("status", ex.getStatus());
        return p;
    }

    /**
     * Bean Validation failures, turned into a field-by-field report.
     *
     * This overrides the base class's version rather than being a new
     * @ExceptionHandler, because ResponseEntityExceptionHandler already claims
     * MethodArgumentNotValidException. Declaring both would be an ambiguous
     * mapping and the context would fail to start.
     *
     * A 400 that only says "validation failed" forces the client author to guess.
     * The `errors` property names each rejected field and why, which is the
     * difference between an error a developer can act on and one they cannot.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        Map<String, String> errors = new TreeMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.put(fe.getField(), fe.getDefaultMessage()));

        ProblemDetail p = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "The request body failed validation");
        p.setTitle("Validation failed");
        p.setType(TYPE_VALIDATION);
        p.setProperty("errors", new LinkedHashMap<>(errors));

        return ResponseEntity.badRequest().body(p);
    }

    /**
     * The safety net.
     *
     * Logs the real cause at ERROR with the stack trace, and tells the client
     * nothing beyond "we broke". An exception message is an internal detail and
     * has no business on the wire - it leaks class names, table names and
     * sometimes credentials.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail unexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        ProblemDetail p = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "The request could not be completed");
        p.setTitle("Internal server error");
        p.setType(TYPE_INTERNAL);
        return p;
    }
}
