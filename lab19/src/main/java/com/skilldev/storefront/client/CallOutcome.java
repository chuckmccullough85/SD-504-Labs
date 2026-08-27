package com.skilldev.storefront.client;

import java.time.Duration;

/**
 * What happened when we called the store API: succeeded, failed, or timed out.
 *
 * WHY A SEALED INTERFACE AND NOT AN ENUM
 * --------------------------------------
 * An enum is the right tool when the variants are just names - OrderStatus is
 * ACCEPTED or CANCELLED and that is all there is to say. Here the variants carry
 * DIFFERENT DATA. A success has a product count and a duration. A failure has an
 * HTTP status. A timeout has neither - only how long we waited. Modelling that
 * with one class and three mostly-null fields is how you end up reading
 * `if (o.status != 0)` to work out which case you are in.
 *
 * `sealed` says: these three are the only possibilities, and the compiler may
 * rely on it. That is what makes the switch in describe() exhaustive without a
 * default clause - and what makes adding a fourth variant a compile error at
 * every point that decides something, instead of a silent fall-through.
 *
 * The nested records are implicitly permitted, so no `permits` clause is needed.
 */
public sealed interface CallOutcome {

    /** The call returned a catalog, and how long it took. */
    record Ok(int products, Duration took) implements CallOutcome {}

    /** The far end answered, with a status we did not want. */
    record Failed(int status, String detail) implements CallOutcome {}

    /** The far end did not answer in time. This is the case a missing timeout hides. */
    record TimedOut(Duration after) implements CallOutcome {}

    /**
     * One line describing any outcome.
     *
     * The case labels here are RECORD PATTERNS: `case Ok(int products, Duration
     * took)` matches the variant and pulls its components out as local variables
     * in the same breath, so there is no cast and no accessor call. Note there is
     * no `default` - the interface is sealed, so the compiler can prove these
     * three cases are all of them. Delete one and this stops compiling, which is
     * exactly the reminder you want.
     */
    static String describe(CallOutcome outcome) {
        return switch (outcome) {
            case Ok(int products, Duration took) ->
                    "OK       %d products in %d ms".formatted(products, took.toMillis());
            case Failed(int status, String detail) ->
                    "FAILED   HTTP %d - %s".formatted(status, detail);
            case TimedOut(Duration after) ->
                    "TIMEOUT  gave up after %d ms - with no timeout set, this thread would still be waiting"
                            .formatted(after.toMillis());
        };
    }
}
