# Resource model for the Online Store

Filled in during the Lesson 3 lab, then implemented over Lessons 4 to 10.

The point of writing this table BEFORE any code is that every argument about the
API happens here, where changing your mind costs one line. Once a URI is
published, someone has written a client against it.

| Resource | URI | Method | Success | Failure | Safe? | Idempotent? |
|---|---|---|---|---|---|---|
| Product collection | `/products` | GET | 200 + array | - | yes | yes |
| Product | `/products/{sku}` | GET | 200 + object | 404 unknown SKU | yes | yes |
| Order collection | `/orders` | POST | 201 + Location | 400 invalid, 409 out of stock | no | no* |
| Order | `/orders/{id}` | GET | 200 + object | 404, 401 unauthenticated | yes | yes |
| Order cancellation | `/orders/{id}/cancel` | POST | 200 + object | 403 not a manager | no | yes |

\* POST /orders is made idempotent by the client sending an `Idempotency-Key`
header (Lesson 7). Without one, a retry creates a second order.

## The rules this table encodes

1. **A URI names a thing, not an action.** `/products/SD-1001` is a product.
   `/getProduct?sku=SD-1001` is a remote procedure call wearing a URL.
2. **The method is the verb.** If the URI contains a verb, the method is not
   doing its job.
3. **Safe means no side effects.** A GET must be free to be cached, prefetched
   and retried by anything in the path, none of which will ask permission.
4. **Idempotent means repeating it is harmless.** This is what makes retrying
   safe, and it is why the network can be unreliable without the API being
   unreliable.
5. **The status code is part of the contract.** A client branches on it before it
   reads the body, so 404 and 409 must mean different things and mean them
   consistently.

## Deliberate omissions

Cancellation is modelled as `POST /orders/{id}/cancel` rather than
`DELETE /orders/{id}`. An order is a business record; it is not deleted, it
changes state. DELETE would say the wrong thing, and a purist URI would cost
honesty about what the system actually does.
