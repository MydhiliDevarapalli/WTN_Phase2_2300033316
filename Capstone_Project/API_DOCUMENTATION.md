# API Documentation

Gateway default: `http://localhost:8080/api`.

## Product Service

- `GET /products`: active catalog page; `search`, `categoryId`, `minPrice`, `maxPrice`, `page`, `size`, `sort`.
- `GET /products/{id}`: active product details.
- `GET /categories`: categories in name order.

Admin catalog routes require a JWT whose role is `ROLE_ADMIN`:

- `GET /admin/products`: paginated catalog including hidden products.
- `POST /admin/products`: create a product with `name`, `description`, `brand`, `price`, `stock`, `imageUrl`, `categoryId`, and `active`.
- `PUT /admin/products/{id}`: replace editable product fields.
- `DELETE /admin/products/{id}`: hide a product from the storefront (soft delete).

Public catalog endpoints remain read-only. Product Service validates the token signature and issuer itself and enforces the admin role on every admin route.

## Auth Service

- `POST /auth/register`: register a customer, BCrypt hash, issue access JWT.
- `POST /auth/login`: verify credentials and issue access JWT.
- `GET /auth/me`: authenticated account claims.
- `GET /auth/addresses`: list the authenticated customer's addresses, default first.
- `POST /auth/addresses`: create an address. The first one becomes default automatically.
- `PUT /auth/addresses/{id}`: replace an owned address and optionally make it default.
- `DELETE /auth/addresses/{id}`: remove an owned address; deleting the default promotes the most recently saved remaining address.
- `GET /auth/addresses/{id}`: retrieve one owned address for order review.

Register body: `{ "name": "A Customer", "email": "customer@example.com", "phone": "optional", "password": "at-least-eight-characters" }`. Login body: `{ "email": "customer@example.com", "password": "..." }`. Success includes `token`, `tokenType`, `expiresIn`, and `user`. JWT secret comes from `JWT_SECRET` (minimum 32 UTF-8 bytes).

Address body: `{ "label": "Home", "recipientName": "A Customer", "phone": "+1 555 0100", "line1": "12 Example Street", "line2": "optional", "city": "Sample City", "region": "CA", "postalCode": "90210", "country": "US", "defaultAddress": true }`. All address routes require a JWT and only operate on the token owner's records.

## Cart Service

All routes require a JWT and derive owner from its `userId` claim.

- `GET /cart`: items and subtotal.
- `POST /cart/items`: `{ "productId": 1, "quantity": 1 }`.
- `PUT /cart/items/{productId}`: `{ "quantity": 2 }`.
- `DELETE /cart/items/{productId}`; `DELETE /cart`.
- `GET /wishlist`; `POST /wishlist/{productId}`; `DELETE /wishlist/{productId}`.

Cart operations check current product availability. They do not reserve stock.

## Inventory Service

Internal service endpoints. Both require a user JWT and `X-Service-Key` matching `INVENTORY_INTERNAL_API_KEY`; the key is only configured in Order and Inventory containers.

- `POST /inventory/reservations`: `{ "reservationId": "UUID", "lines": [{ "productId": 1, "quantity": 1 }] }`. All lines reserve atomically or none do. Repeated matching active requests are idempotent.
- `POST /inventory/reservations/{reservationId}/release`: release a hold. Release is idempotent for an already released reservation.

Reservations expire after 15 minutes by default.

## Order Service

All endpoints require a user JWT; the owner is derived from the token.

- `POST /orders/checkout` with `Idempotency-Key: <UUID>` and body `{ "addressId": "<saved-address-UUID>" }`: verifies the address belongs to the caller, loads the current cart, calculates delivery (free at $100, otherwise $8), reserves inventory, snapshots address/prices/items, and creates a pending-payment order.
- `GET /orders`: current user's history.
- `GET /orders/{orderId}`: current user's order details.
- `POST /orders/{orderId}/cancel`: cancel a `PENDING_PAYMENT` order and request reservation release.

A created order has `status=PENDING_PAYMENT` and `paymentStatus=PENDING`. Inventory is held for 33 minutes. Payment Service can create a Stripe Checkout Session for an owned pending order; only a verified Stripe webhook can confirm payment and commit inventory.

## Payment Service

- `POST /payments/checkout-sessions` (JWT): `{ "orderId": "<order-uuid>" }`; returns Stripe `sessionId`, `checkoutUrl`, order ID, amount, currency, and expiry. A single session is reused per order.
- `GET /payments/sessions/{sessionId}` (JWT): returns status only to the owning customer.
- `POST /payments/webhooks/stripe` (public route): requires Stripe's `Stripe-Signature` header and raw body. Signature, timestamp, stored session amount, and currency are validated before applying an order result.

Set `STRIPE_SECRET_KEY` and `STRIPE_WEBHOOK_SECRET`. Configure Stripe to deliver checkout session completed, async payment succeeded/failed, and expired events to `/api/payments/webhooks/stripe`. Missing Stripe configuration returns an unavailable response; it never reports a payment as successful.

Order Service's `/internal/orders/{orderId}/payment-result` and Inventory Service's internal commit/release routes require their service keys and are not customer APIs.

## Pending

Delivery and review workflows, Kafka event flows, and broader admin APIs remain unimplemented. Backend endpoint behavior, including Stripe callback integration, has not been runtime-verified in this environment.
