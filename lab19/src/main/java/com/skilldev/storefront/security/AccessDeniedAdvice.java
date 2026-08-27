package com.skilldev.storefront.security;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Hands authorisation failures back to Spring Security instead of answering them.
 *
 * This rethrow is deliberate and it is load-bearing. @PreAuthorize signals a
 * denial by throwing AccessDeniedException, which reaches @RestControllerAdvice
 * BEFORE it reaches the security filter chain. Letting GlobalExceptionHandler's
 * catch-all answer it turned every denied request into a 500 - the API reporting
 * its own security control as a server fault, so a client could not tell "you may
 * not do that" from "we are broken".
 *
 * Rethrowing puts the decision back where it belongs, in
 * ExceptionTranslationFilter, which knows something this class does not - whether
 * the caller was authenticated. An authenticated caller gets 403; an anonymous one
 * gets 401 and a prompt to authenticate. Answering 403 here would be wrong for
 * half the cases.
 *
 * It lives in its own advice, at HIGHEST_PRECEDENCE, for two reasons. Ordering:
 * across several @ControllerAdvice beans the first one with a handler for the
 * exception wins, so this must be consulted before the catch-all. And packaging:
 * GlobalExceptionHandler exists from Lesson 10, four lessons before Spring
 * Security is on the classpath - keeping the security import out of it means the
 * earlier lesson snapshots still compile.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AccessDeniedAdvice {

    @ExceptionHandler(AccessDeniedException.class)
    public void rethrow(AccessDeniedException ex) {
        throw ex;
    }
}
