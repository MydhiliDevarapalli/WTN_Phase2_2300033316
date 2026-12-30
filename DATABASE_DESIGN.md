# Database Design

Each service owns its schema. No cross-service foreign keys are used.

## Implemented schemas

- `ecommerce_product_db`: `categories`, `products`; unique category name/slug, product/category FK within schema, price/stock/rating checks, indexes, and four categories/eight sample products.
- `ecommerce_auth_db`: `users` with UUID string ID, name, unique email, optional phone, BCrypt hash, role, enabled flag, and timestamp.
- `customer_addresses` in `ecommerce_auth_db`: owner FK, delivery/contact fields, default flag, timestamp, and a generated unique owner key that enforces at most one default address per customer.
- `ecommerce_cart_db`: `cart_items` and `wishlist_items`, unique `(user_id, product_id)` constraints.
- `ecommerce_inventory_db`: `inventory_stock` keyed by product ID with available/reserved/sold quantities and optimistic version. `inventory_reservations` records owner/status/expiry; `inventory_reservation_lines` stores reserved quantities. The migration seeds stock aligned with current catalog seed IDs.
- `ecommerce_order_db`: `orders` stores owner, per-user idempotency key, status, payment status, payment reference, reservation ID, currency, total/delivery fee, and a delivery-address snapshot. `order_items` stores product/name/image/unit-price/quantity snapshots and has an order FK within the schema.
- `ecommerce_payment_db`: `payment_attempts` stores a unique order/session mapping, owning user, Stripe checkout URL, amount/currency, status, payment intent reference, and creation/update timestamps. Flyway owns the schema migration.

The Compose init script creates separate DB users for each implemented schema. Order/cart/inventory services use their own schemas and call other services over HTTP.

## Pending schemas/migrations

Delivery has a schema but its business tables/migrations are pending. Review and broader admin data design are pending.
