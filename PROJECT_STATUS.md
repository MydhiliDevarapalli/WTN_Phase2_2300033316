# Project Status

## Local implementation

- NEXORA React storefront with API-backed catalog, categories, search/filter/sort, product details, cart, wishlist, authentication, address book, admin product catalog, checkout, and order history.
- Eight Spring services: API Gateway, Eureka, Auth, Product, Cart, Inventory, Order, and Payment. Auth uses BCrypt and HS256 JWTs; services enforce ownership and roles.
- Service-owned MySQL schemas and Flyway migrations, including payment attempts and order payment references.
- Checkout snapshots address and order items, computes delivery server-side, reserves inventory, and waits for verified payment before confirmation.
- Stripe Checkout verifies signed webhooks and saved amount/currency before updating orders and inventory. Stripe settings are optional for local browsing.
- Direct Windows PowerShell local launcher, MySQL schema/user SQL scripts, and local setup guide are included. Docker is not required for normal development.

## Verification

- Maven `test` passed for the full 8-service reactor after fixing the duplicate Payment configuration and inventory test expectation.
- `npm run build` passed.
- Maven POM XML and local PowerShell scripts parse successfully.
- Local MySQL is listening on port 3306, but credentials were not available here, so migrations and full stack startup against MySQL have not run.
- Eureka starts with Maven `spring-boot:run`. Its health endpoint reports disk-space DOWN because this machine currently reports zero free bytes on C:.
- Stripe end-to-end payment and browser responsive visual checks remain unverified.

## Remaining work

- Free local disk space, configure `.env.local`, create schemas/user, run `scripts/start-local.ps1`, then validate API and browser flows against MySQL.
- Configure Stripe test credentials and a local webhook forwarder to exercise payment end to end.
- Kafka event producers/consumers, delivery/review flows, and broad admin modules/analytics remain incomplete.

The current source builds and its existing backend unit tests pass. Full local runtime verification still needs a working local database account and free disk space.
