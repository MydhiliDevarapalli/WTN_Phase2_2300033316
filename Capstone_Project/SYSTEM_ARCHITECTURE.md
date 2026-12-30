# System Architecture

## Service boundaries

- React/Vite storefront calls Spring Cloud Gateway. Eureka provides service discovery.
- Auth Service owns users and saved delivery addresses; it issues BCrypt-authenticated HS256 JWTs.
- Product Service owns catalog and category data, public listing, and admin product operations.
- Cart Service owns customer carts and wishlists. Inventory Service separately owns stock, atomic holds, commits, releases, and expiry.
- Order Service owns order/address/item snapshots and validates checkout ownership and pricing.
- Payment Service owns Stripe Checkout attempts and webhook verification. Delivery Service is scaffolded; delivery and review workflows are not yet implemented.
- Each running service has a separate MySQL schema with Flyway migrations. Kafka is present in Compose but currently has no event consumers/producers.

## Checkout and payment

1. Customer selects a saved address. Order Service fetches the authenticated cart/address, computes delivery and total, and reserves inventory.
2. Order Service creates a `PENDING_PAYMENT` order with item and address snapshots.
3. Payment Service fetches that order using the customer's forwarded JWT, checks ownership and pending state, and creates one idempotent Stripe Checkout Session for the order total.
4. Stripe sends an event to `/api/payments/webhooks/stripe`. Payment Service checks the timestamped HMAC signature against the raw request body and compares the signed session amount/currency to the stored attempt.
5. Only a verified paid event invokes the Order Service internal callback. Order Service serializes payment/cancel transitions and commits the inventory hold before setting `CONFIRMED` / `PAID`.
6. Failed/expired checkout releases the hold. If a paid result arrives after the order can no longer be confirmed, the service requests an idempotent Stripe refund and marks the order for refund processing.
7. The success-return page polls Payment and Order APIs; it cannot set success based on the redirect alone.

Stripe is not considered operational until test credentials and a reachable webhook forwarder are configured. A payment attempt cannot be confirmed from the frontend.

## Runtime baseline and verification

Spring Boot 3.5.15, Spring Cloud 2025.0.3, Java 17. Maven tests pass. Normal development uses local MySQL and runs Java/Vite directly; Docker is not required. Full API runtime verification is pending local MySQL credentials and free disk space. See `SETUP_GUIDE.md` for the Windows local run steps.
