# NEXORA – Shop Beyond Ordinary

NEXORA is a local full-stack e-commerce application built with React/Vite, Spring Boot microservices, MySQL, Spring Security/JWT, and Spring Cloud Gateway/Eureka.

## Start locally

1. Prepare MySQL databases and a local app user as described in [SETUP_GUIDE.md](SETUP_GUIDE.md).
2. Copy `.env.local.example` to `.env.local` and set local MySQL/admin credentials.
3. Run `npm install` in `frontend/`.
4. Run `./scripts/start-local.ps1` from PowerShell at the project root.
5. Open `http://localhost:5173`. Stop with `./scripts/stop-local.ps1`.

The local script starts each Spring service directly from source with Maven, waits for health checks, and then starts Vite. Docker and deployment are not part of the local workflow. Run `mvn test` from the project root when you want the full unit test suite.

## Current scope

Implemented local services cover authentication, product catalog, cart/wishlist, inventory reservation, order checkout, Stripe payment integration, service discovery, and API Gateway. Delivery/reviews, broad admin workflows, and Kafka event processing are still incomplete. See [PROJECT_STATUS.md](PROJECT_STATUS.md).
