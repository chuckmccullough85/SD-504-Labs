package com.skilldev.storefront.domain;

/**
 * The states an order can be in.
 *
 * This was a String until Lesson 13. A String status compiles happily when it is
 * misspelled - `setStatus("CANCELED")` with one L is a bug the compiler cannot
 * see, the database cannot reject, and a test only catches if someone thought to
 * write it. As an enum the same typo does not compile.
 *
 * The second gain is the one Lesson 13 is really about: a `switch` over an enum,
 * written as an EXPRESSION, must be exhaustive. Add a SHIPPED constant here and
 * every switch that decides something per-status stops compiling until it says
 * what SHIPPED means. That is the compiler enforcing a decision that a chain of
 * if/else would let you forget.
 *
 * Stored with @Enumerated(EnumType.STRING), so the column still reads ACCEPTED
 * and CANCELLED. Ordinal storage would write 0 and 1, and reordering the
 * constants here would silently rewrite the meaning of every existing row.
 */
public enum OrderStatus {

    /** Accepted, and not yet cancelled. The state every order starts in. */
    ACCEPTED,

    /** Cancelled by a manager. Terminal - see OrderService.cancel. */
    CANCELLED
}
