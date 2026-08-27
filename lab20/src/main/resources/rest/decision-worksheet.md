# REST or SOAP? A decision worksheet

Completed in the Lesson 20 capstone, against the service the class has spent five
days building - which by then exposes the SAME catalog operation over both
protocols. Answer from what you observed, not from what you have read.

## What you measured

| | REST (`GET /products/SD-1001`) | SOAP (`<getProductRequest>`) |
|---|---|---|
| Request bytes on the wire | | |
| Response bytes on the wire | | |
| Callable from a browser address bar | | |
| Contract document | OpenAPI at `/v3/api-docs` | WSDL at `/ws/products.wsdl` |
| Client generation needed to call it | | |
| How an unknown SKU is reported | | |
| Where the SKU format rule is enforced | | |

## The questions that actually decide it

1. **Who is the consumer?** A browser or a mobile app settles it: REST. A partner
   organisation's integration team with a generated client and a change-control
   process may genuinely prefer WSDL.
2. **Is the contract negotiated or published?** SOAP's strength is a contract two
   organisations agree and freeze. REST's strength is a contract one team
   publishes and evolves.
3. **Where must validation live?** The XSD in this project rejects a malformed SKU
   before any application code runs. The REST API enforces the same rule in
   `@ValidSku`. Both work; only one is enforceable by the consumer's toolchain
   before a message is ever sent.
4. **What does failure have to look like?** SOAP faults are part of the envelope.
   HTTP status codes are part of the protocol. Neither is better - but a client
   that already speaks HTTP gets the second one for free.
5. **What already exists?** The most common real answer in 2026 is neither "REST"
   nor "SOAP" but "REST for what we are building, and a SOAP client for the system
   we must integrate with." That is why Lesson 16 exists.

## The honest conclusion

Write down which you would choose for:

- a public product catalog read by a single-page application: ______________
- an order feed consumed by three partner ERPs under contract: ______________
- an internal call between two services your team owns: ______________

If all three answers are the same, you have chosen a habit rather than a design.
