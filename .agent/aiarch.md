# DiagnostiqAI Architecture

## Project overview
DiagnostiqAI is a separate web app for guided equipment troubleshooting. The React client calls a Spring Boot API; the API stores users, assets and troubleshooting records in MySQL. Keep the two repositories aligned through this document and the API contract.

## Tech stack, ports and URLs
- Frontend: React with Vite, JavaScript, port 5173. Local URL: http://localhost:5173
- Backend: Java with Spring Boot and Maven, port 8080. Local URL: http://localhost:8080
- Database: MySQL on localhost:3306. Use a dedicated database named diagnostiqai; do not change or reconfigure the MySQL server or port.
- These HTTP ports were checked and were free on 7 December 2026. Before starting a service, check its port again. If occupied, choose another free port and update this document and the client API configuration. Never stop, replace or reconfigure an unrelated website or service.
- Browser API base URL in development: http://localhost:8080. Configure Vite to allow the chosen frontend port to change rather than forcing a conflicting port.

## Backend layers
Requests pass through Controller, Service, Repository, then MySQL. Controllers validate HTTP input and map DTOs; services enforce business rules; repositories use Spring Data JPA; entities represent stored data. Keep authentication and shared error handling in security/configuration and exception-handler components. Do not put business rules in controllers.

## Backend folder structure
`backend/src/main/java/com/diagnostiqai/`
- `config/` — CORS, application and security configuration
- `security/` — JWT cookie filter, token service and authentication handlers
- `controller/customer/` — customer APIs under `/api`
- `controller/admin/` — admin APIs under `/admin`
- `service/`, `repository/`, `entity/`, `dto/`, `exception/`
- `backend/src/main/resources/` — application configuration and database migrations
- `backend/src/test/` — automated tests

## Frontend folder structure
`frontend/src/`
- `app/` — application setup, routes and shared layout
- `api/` — HTTP client and API functions
- `components/` — reusable interface components
- `features/auth/`, `features/troubleshooting/`, `features/assets/`, `features/admin/` — feature pages and logic
- `hooks/`, `styles/`, `utils/`
- Keep environment-specific API base URLs in Vite environment files; never store secrets in the frontend.

## Database tables
Use migrations as the source of truth for schema changes. Initial tables:
- `users`: id, email, password_hash, display_name, role, active, created_at
- `assets`: id, asset_code, name, area, description, active, created_at
- `troubleshooting_sessions`: id, user_id, asset_id, status, symptom, diagnosis, recommended_action, created_at, updated_at
- `session_messages`: id, session_id, author_type, message, created_at
- `audit_logs`: id, actor_user_id, action, target_type, target_id, created_at
Use foreign keys, timestamps and indexes for lookup fields. Never store a plain-text password or JWT in a table.

## Authentication and authorization
Login verifies the password hash and sets a signed JWT in an HTTP-only cookie named `authToken`. Set Secure in HTTPS environments and choose SameSite deliberately; use CSRF protection for cookie-authenticated state changes. Do not return the token in JSON or expose it to browser JavaScript. Logout clears the cookie. Customer routes start with `/api`; admin routes start with `/admin`. Require authentication by default, enforce roles on the server, and deny customer access to admin routes. Validate every request and avoid logging credentials, cookies or tokens.

## API conventions
Use JSON, UTF-8, plural resource names, standard HTTP methods and status codes. Customer endpoints begin `/api`; admin endpoints begin `/admin`. Keep request and response DTOs separate from entities. Return consistent errors with a safe message, status and optional field details; never return stack traces. Configure credentialed CORS only for the frontend's actual origin. The browser client must send credentials for cookie authentication. Versioning can be added under these prefixes if needed.

## Coding rules
Use clear names and small focused classes and components. Keep secrets and local credentials out of Git; provide safe example configuration. Validate inputs at the boundary, use database migrations, document API changes here, and add tests for security and business rules. Do not hard-code ports in multiple places. Preserve unrelated websites, services and MySQL configuration.

## Current progress
Both GitHub repositories are empty and ready for the initial application scaffold. This document establishes the shared architecture; no application code or database tables have been created yet.
