# Run NEXORA locally on Windows

The normal development flow runs React and all Spring services directly on your computer. It uses your installed MySQL Server and does not require Docker.

## 1. Prepare MySQL once

Make sure MySQL Server 8 is running on `localhost:3306`.

1. Open MySQL Workbench and connect as your MySQL administrator.
2. Open and execute `scripts/local-databases.sql` to create the service databases.
3. Open `scripts/local-user.sql`, replace `replace-with-your-local-password`, and execute it. This creates one local-only account with rights to the six app databases.
4. Copy `.env.local.example` to `.env.local`. Put that same MySQL username/password in `NEXORA_DB_USER` and `NEXORA_DB_PASSWORD`. Keep `.env.local` private; Git ignores it.

You can use another MySQL account if it already has permissions on all six schemas.

## 2. Install frontend packages

From a terminal in `frontend/`:

```powershell
npm install
```

Install Java 17 or later. The project uses Maven; `scripts/start-local.ps1` uses Maven from PATH or an existing Maven wrapper cache.

## 3. Build and run the full stack

From the project root in PowerShell:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\start-local.ps1
```

The script starts Eureka and the Spring services from source with Maven's `spring-boot:run` goal in dependency order, waits for their health endpoints, then starts Vite. Open `http://localhost:5173`; the frontend calls the API through `http://localhost:8080/api`.

Backend logs are written under `logs/local/`. Stop only the processes started by this script with:

```powershell
.\scripts\stop-local.ps1
```

## Demo account and payment

Auth Service creates the admin account from `ADMIN_EMAIL` and `ADMIN_PASSWORD` in `.env.local` on first startup. Customer accounts can be registered in the storefront. If a matching admin already exists in MySQL, its existing password stays unchanged.

Stripe settings are optional for local browsing, accounts, cart, and order workflows. To use hosted test checkout, set Stripe test credentials and configure a local Stripe CLI webhook forwarder to `http://localhost:8080/api/payments/webhooks/stripe`. Blank Stripe settings safely leave payment unavailable.

Kafka is not needed to start this current local implementation. It is present in the repository infrastructure but the business event workflows are not implemented yet.
