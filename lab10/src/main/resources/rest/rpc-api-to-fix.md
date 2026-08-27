# An API to critique

Used in the Lesson 3 lab. Every one of these endpoints is real - each is modelled
on something that has shipped. Find what is wrong with each, then write the
version that belongs in `resource-model.md`.

| # | The endpoint as shipped | What is wrong | The fix |
|---|---|---|---|
| 1 | `GET /getProduct?sku=SD-1001` | | |
| 2 | `POST /products/SD-1001/delete` | | |
| 3 | `GET /createOrder?sku=SD-1001&qty=2` | | |
| 4 | `POST /orders` returns `200 OK` with `{"ok": true}` | | |
| 5 | `POST /orders` returns `200 OK` with `{"error": "out of stock"}` | | |
| 6 | `GET /orders/all` | | |
| 7 | `POST /updateOrderStatus` with the id in the body | | |

## Notes for the discussion

Number 3 is the one to spend time on. A GET that creates an order is not a style
violation - it is a defect that only appears in production, because anything in
the request path is entitled to repeat a GET without asking: a browser
prefetcher, a proxy, a retrying client library, a link checker. Teams have
discovered this by finding duplicate orders they cannot explain.

Number 5 is the most common of all: a 200 carrying an error. Every client must
now parse the body to discover whether the call worked, which means the status
code has been thrown away and every client author has to be told the private
convention. This is what Lesson 10's Problem Details fix.
