# Local Demo Account Setup

Auth Service creates the administrator account on first startup when `ADMIN_EMAIL` and `ADMIN_PASSWORD` are set in `.env`. Set a unique local password of 12 to 72 UTF-8 bytes. The repository contains placeholders only; it does not contain a working credential.

Customer accounts are created through `POST /api/auth/register` or the storefront registration page. Customer registration cannot grant an admin role.

If the MySQL volume already contains the configured admin email, startup keeps its existing password. To rotate it, update the account through an intentional credential-management flow or use a fresh local development database.
