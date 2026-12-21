# Paths - Backend API

> **Project Repositories:** **Backend (Java / Spring Boot + PostGIS)** *(this repo)* | [Android App (Kotlin / Jetpack Compose)](https://github.com/Skrilex19/Paths_mobile)

REST API backend for **Paths** - a crowdsourced mountain trail safety platform for reporting, verifying, and discussing hazards on hiking trails.

## Key Features

- **Geospatial Queries (PostGIS):** Stores hazards as `GEOMETRY(Point, 4326)` and serves active reports inside the visible map bounding box (`ST_Within`) or within a GPS radius (`ST_DWithin`).
- **Community Verification & Dynamic Expiration:** Confirmations extend a hazard's lifetime (`expiresAt`), while denials shorten it until the report is automatically cleared (`CLEARED`). Protected by server-side GPS geofencing (Haversine distance), owner voting restrictions, and vote correction.
- **Authentication & 2FA (SMTP):** Stateless JWT authentication with BCrypt password hashing, mandatory email activation, optional 2FA login, code-confirmed 2FA toggle, password change/reset via 6-digit OTP codes (`SecureRandom`, 10-minute TTL), and transactional account deletion.
- **Trail Forum:** General hiking discussions and threads optionally linked to specific map reports (`report_id` nullable FK; deleting a report preserves the discussion).
- **Reverse Geocoding & Nearby Hikers:** Suggests place names via OpenStreetMap Nominatim (`locationName`) and counts active hikers within 10 km using a privacy-friendly in-memory `ConcurrentHashMap` (15-minute window, no GPS history persisted).
- **Role-Based Access (`USER` / `ADMIN`):** Users manage their own reports and forum posts; administrators can moderate all content.

## Tech Stack

- **Backend:** Java 21, Spring Boot 4.1, Spring Security (JWT + BCrypt), Spring Data JPA, Hibernate Spatial, Spring Boot Mail (Gmail SMTP)
- **Database:** PostgreSQL 16 + PostGIS 3.4 (Docker)
- **Build:** Maven (`./mvnw`)

## Main API Endpoints

- **Auth (`/api/auth`):** `/register`, `/verify-email`, `/login`, `/verify-2fa`, `/forgot-password`, `/reset-password`, `/me`, `/refresh`, `/change-password-code`, `/change-password`, `/toggle-2fa-code`, `/toggle-2fa`, `/delete-account`
- **Reports (`/api/reports`):** `/categories`, `/bbox`, `/nearby`, `/my`, `/all` (ADMIN), `/{id}/vote`, `/{id}` (PUT/DELETE), `/resolve-location`, `/nearby-users`
- **Forum (`/api/forum`):** `/threads` (GET/POST), `/threads/{id}` (DELETE), `/threads/{id}/messages` (GET/POST), `/messages/{id}` (DELETE)

## Local Setup

1. Start PostgreSQL + PostGIS:
   ```bash
   docker compose up -d
   ```
2. Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties` and set your JWT secret and SMTP credentials (e.g. Gmail App Password).
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
The API runs on `http://localhost:8080`.
