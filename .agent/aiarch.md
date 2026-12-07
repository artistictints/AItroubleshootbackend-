# DiagnostiqAI Architecture

## Project overview
DiagnostiqAI is a separate web app for guided equipment troubleshooting. The React client calls a Spring Boot API backed by MySQL.

## Tech stack, ports and URLs
- Frontend: React with Vite, JavaScript, port 5174. Local URL: http://localhost:5174
- Backend: Java with Spring Boot and Maven, port 8083. Local URL: http://localhost:8083
- Database: MySQL at localhost:3306, database Ai_db. Do not change the MySQL server or port.
- Check ports before starting services. If occupied, choose another free port and update this document and frontend API configuration. Never stop, replace or reconfigure an unrelated website or service.

## Backend layers and structure
Requests pass through Controller -> Service -> Repository -> Entity. Controllers validate HTTP input and map DTOs; services enforce business rules; repositories access JPA entities in MySQL.
- `controller/` — customer APIs under `/api`
- `admincontrollers/` — admin APIs under `/admin`
- `service/`, `adminservices/`, `repository/`, `entity/`, `dto/`, `filter/`, `exception/`
- `src/main/resources/` — application configuration

## Frontend structure
`frontend/src/` contains app setup, API client, reusable components, and auth, troubleshooting, assets and admin features. Keep the API base URL in environment configuration.

## Database tables
Initial tables: users, assets, troubleshooting_sessions, session_messages, audit_logs. Use foreign keys and timestamps. Never store plain-text passwords or JWTs.

## Authentication and authorization
Login uses a JWT in an HTTP-only cookie named `authToken`. Customer routes start with `/api`; admin routes start with `/admin`. Enforce roles on the server. Never expose credentials or tokens in responses or logs.

## API conventions
Use JSON, DTOs, standard HTTP methods and status codes, validation, and safe consistent errors. Configure CORS for the actual frontend origin.

## Coding rules
Use clear names, focused classes, constructor injection, validated DTOs, and safe environment variables. Preserve unrelated services and ports.

## Current progress
Spring Boot Maven configuration, MySQL settings, user role/entity/repository, and registration endpoint are in the backend repository. Frontend is a React/Vite app with registration UI. Backend uses 8083 and frontend uses 5174.
