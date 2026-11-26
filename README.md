# Stark Vehicle Management System (VMS) Backend

A secure, maintainable, RESTful backend service built with Java and Spring Boot for managing user authentication and vehicle fleet records. Designed as an independent API backend for the separate Flutter Web frontend (`stark_vms_frontend`).

---

## 1. Project Overview

**Stark VMS Backend** handles:
- User registration and stateless JWT-based authentication
- BCrypt password hashing and custom password strength validation
- Role-based authorization (`USER`, `ADMIN`)
- Full Vehicle CRUD operations with strict service- and database-level `vehicleNumber` uniqueness enforcement
- Pagination, sorting, searching, and multi-attribute filtering for vehicle listings
- Centralized, consistent JSON error handling and OpenAPI 3 / Swagger documentation

---

## 2. Technology Stack

| Category | Technology |
|---|---|
| Language & Runtime | Java 21 (bytecode target; verified on JDK 26) |
| Framework | Spring Boot 4.2.0 (Spring Framework 7.1.0) |
| Build Tool | Apache Maven (Maven Wrapper `mvnw` / `mvnw.cmd` included) |
| Web & Validation | Spring WebMVC, Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Persistence | Spring Data JPA, Hibernate ORM |
| Database & Migrations | MySQL 8, MySQL Connector/J, Flyway (`spring-boot-starter-flyway`, `flyway-mysql`) |
| Security & Auth | Spring Security, BCrypt Password Encoder, JJWT `0.12.6` |
| API Documentation | Springdoc OpenAPI / Swagger UI (`springdoc-openapi-starter-webmvc-ui:2.8.5`) |
| Utilities | Lombok |
| Testing | Spring Boot Test, Spring Security Test, JUnit 5, Mockito, H2 In-Memory DB (test scope) |

---

## 3. Architecture Explanation

This project uses the traditional **Spring Boot Layered Architecture** with strict separation of concerns and constructor-based dependency injection:

```text
HTTP Request ──► Security Filter Chain (JwtAuthenticationFilter)
                       │
                       ▼
                 Controller Layer        (HTTP routing, DTO validation, response wrapping)
                       │
                       ▼
                 Service Layer           (Interfaces + impl/: business rules, duplicate checks, transactions)
                       │
                       ▼
                 Repository Layer        (Spring Data JPA + JpaSpecificationExecutor)
                       │
                       ▼
                 MySQL Database          (Flyway-managed schema & unique constraints)
```

Key architectural guarantees:
- Controllers never contain business logic and never access repositories directly.
- JPA entities (`User`, `Vehicle`) are never exposed directly through REST endpoints; dedicated Request and Response DTOs are used everywhere.
- Cross-cutting error handling is centralized in `GlobalExceptionHandler` (`@RestControllerAdvice`), and filter-chain security errors (`401`, `403`) delegate through `HandlerExceptionResolver` to produce the exact same `ErrorResponse` JSON structure.

---

## 4. Project Folder Structure

```text
stark-vms-backend/
├── src/
│   ├── main/
│   │   ├── java/com/stark/vms/
│   │   │   ├── config/
│   │   │   │   ├── EnvLoader.java               # Loads local .env into System properties
│   │   │   │   └── OpenApiConfig.java           # Swagger/OpenAPI Bearer JWT configuration
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java          # POST /api/v1/auth/register & /login
│   │   │   │   ├── HealthController.java        # GET /api/v1/health
│   │   │   │   └── VehicleController.java       # /api/v1/vehicles CRUD, search & pagination
│   │   │   ├── dto/
│   │   │   │   ├── request/                     # RegisterRequest, LoginRequest, VehicleRequest
│   │   │   │   └── response/                    # ApiResponse, AuthResponse, UserResponse, VehicleResponse, PageResponse
│   │   │   ├── entity/
│   │   │   │   ├── Role.java                    # USER, ADMIN
│   │   │   │   ├── User.java                    # User entity implementing UserDetails
│   │   │   │   └── Vehicle.java                 # Vehicle entity
│   │   │   ├── exception/
│   │   │   │   ├── DuplicateResourceException.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── VehicleRepository.java
│   │   │   ├── security/
│   │   │   │   ├── CustomUserDetailsService.java
│   │   │   │   ├── JwtAccessDeniedHandler.java
│   │   │   │   ├── JwtAuthenticationEntryPoint.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── JwtService.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── VehicleService.java
│   │   │   │   └── impl/
│   │   │   │       ├── AuthServiceImpl.java
│   │   │   │       └── VehicleServiceImpl.java
│   │   │   ├── validation/
│   │   │   │   ├── StrongPassword.java
│   │   │   │   └── StrongPasswordValidator.java
│   │   │   └── StarkVmsApplication.java
│   │   └── resources/
│   │       ├── application.properties           # Shared base configuration
│   │       ├── application-dev.properties       # Development profile
│   │       ├── application-prod.properties      # Production profile
│   │       └── db/migration/
│   │           ├── V1__create_users_table.sql
│   │           └── V2__create_vehicles_table.sql
│   └── test/
│       ├── java/com/stark/vms/                  # Unit, integration, security, Flyway & OpenAPI tests
│       └── resources/
│           └── application-test.properties      # Isolated H2 (MySQL mode) test config
├── .env.example
├── .gitignore
├── mvnw / mvnw.cmd
├── pom.xml
└── README.md
```

---

## 5. Prerequisites

- **Java Development Kit (JDK):** Version 21 or newer
- **MySQL Server:** Version 8.0 or newer (for running the application locally)
- **Maven:** Optional (the Maven Wrapper `./mvnw` / `mvnw.cmd` is included)

---

## 6. MySQL Database Setup

1. Start your MySQL Server (default port `3306`).
2. Create the `stark_vms` database:

```sql
CREATE DATABASE IF NOT EXISTS stark_vms
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

3. Schema tables (`users` and `vehicles`), unique constraints (`uq_users_email`, `uq_vehicles_vehicle_number`), and search indexes are created and version-controlled automatically by **Flyway** on startup via:
   - `src/main/resources/db/migration/V1__create_users_table.sql`
   - `src/main/resources/db/migration/V2__create_vehicles_table.sql`

---

## 7. Environment Configuration

Private credentials must **never** be committed to Git. `.env` and `.env.*` are excluded in `.gitignore`, while `.env.example` provides the template.

1. Copy `.env.example` to `.env` in the project root:

   **Windows (PowerShell):**
   ```powershell
   Copy-Item .env.example .env
   ```
   **macOS / Linux:**
   ```bash
   cp .env.example .env
   ```

2. Edit `.env` with your local credentials and a strong random JWT secret (minimum 32 characters / 256 bits):

   | Variable | Description | Example |
   |---|---|---|
   | `SPRING_PROFILES_ACTIVE` | Active Spring profile (`dev` or `prod`) | `dev` |
   | `SERVER_PORT` | HTTP server port | `8080` |
   | `DB_HOST` | MySQL host | `localhost` |
   | `DB_PORT` | MySQL port | `3306` |
   | `DB_NAME` | MySQL database name | `stark_vms` |
   | `DB_USERNAME` | MySQL username | `root` |
   | `DB_PASSWORD` | MySQL password | `your_password` |
   | `JWT_SECRET` | HMAC-SHA signing secret (min 32 bytes) | *(generate random 32+ char key)* |
   | `JWT_EXPIRATION` | Token lifetime in milliseconds (`86400000` = 24h) | `86400000` |
   | `CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins | `*` (dev) / `https://app.example.com` (prod) |

`EnvLoader` automatically loads `.env` before Spring Boot starts. In containerized/cloud deployments, real OS environment variables take precedence over `.env`.

---

## 8. Application Configuration

- **`application.properties`**: Shared base configuration (`spring.profiles.default=dev`, MySQL JDBC settings, `spring.jpa.hibernate.ddl-auto=validate`, Flyway enabled, JWT placeholders with no hardcoded secret fallback).
- **`application-dev.properties`**: Enables `DEBUG` logging for `com.stark.vms` and enables Swagger UI / OpenAPI endpoints.
- **`application-prod.properties`**: Requires `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` explicitly from environment variables, hides error stacktraces/messages from container defaults, sets `INFO` logging, and disables Swagger UI unless `SWAGGER_ENABLED=true`.

---

## 9. How to Run the Backend

### Development Mode

**Windows:**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

### Build & Run Production JAR

1. Build the executable JAR:
   ```powershell
   .\mvnw.cmd clean package
   ```
2. Run with environment variables and the `prod` profile:
   ```powershell
   java -jar target/stark-vms-backend-1.0.0.jar --spring.profiles.active=prod
   ```

---

## 10. Authentication & Health API Documentation

All endpoints wrap successful payloads in `ApiResponse<T>`:
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2026-11-25T19:30:00"
}
```

### Public Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/health` | Service health check (`status: UP`) |
| `POST` | `/api/v1/auth/register` | Register a new user (`USER` role assigned automatically) |
| `POST` | `/api/v1/auth/login` | Authenticate with email & password to receive a Bearer JWT |

#### `POST /api/v1/auth/register`
- **Password Policy (`@StrongPassword`):** 8–64 characters, no spaces, at least one uppercase letter, lowercase letter, digit, and special character.
- **Request:**
```json
{
  "fullName": "John Doe",
  "email": "john.doe@example.com",
  "password": "SecurePass123!"
}
```
- **Response (`201 Created`):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "fullName": "John Doe",
      "email": "john.doe@example.com",
      "role": "USER",
      "createdAt": "2026-11-25T19:30:00"
    }
  },
  "timestamp": "2026-11-25T19:30:00"
}
```

#### `POST /api/v1/auth/login`
- **Request:**
```json
{
  "email": "john.doe@example.com",
  "password": "SecurePass123!"
}
```
- **Response (`200 OK`):** Returns the same `AuthResponse` structure with JWT token and `UserResponse` (password hashes are never returned).

### Unified Error Response Format

All error responses (`400`, `401`, `403`, `404`, `405`, `409`, `500`) follow:
```json
{
  "timestamp": "2026-11-25T19:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/v1/auth/register",
  "validationErrors": {
    "password": "Password must be 8-64 characters long, contain no spaces, and include uppercase, lowercase, digit, and special character"
  }
}
```

---

## 11. Vehicle CRUD API Documentation

All `/api/v1/vehicles/**` endpoints require:
```http
Authorization: Bearer <your_jwt_token>
```
Unauthenticated or invalid/expired tokens receive `401 Unauthorized`; insufficient roles receive `403 Forbidden`.

| Method | Endpoint | Purpose | Success Status |
|---|---|---|---|
| `POST` | `/api/v1/vehicles` | Create a new vehicle | `201 Created` |
| `GET` | `/api/v1/vehicles` | List vehicles (paginated, searchable, filterable) | `200 OK` |
| `GET` | `/api/v1/vehicles/{id}` | Retrieve vehicle details by ID | `200 OK` |
| `PUT` | `/api/v1/vehicles/{id}` | Update an existing vehicle | `200 OK` |
| `DELETE` | `/api/v1/vehicles/{id}` | Delete a vehicle by ID | `200 OK` |

#### `POST /api/v1/vehicles` & `PUT /api/v1/vehicles/{id}` Request Body
All 6 business fields are required (`@NotBlank`):
```json
{
  "vehicleNumber": "DHAKA-METRO-GA-1234",
  "company": "Acme Logistics",
  "type": "Sedan",
  "brand": "Toyota",
  "model": "Corolla",
  "status": "ACTIVE"
}
```
- **Duplicate Vehicle Number Rule:** Creating a duplicate `vehicleNumber` or updating a vehicle to a `vehicleNumber` owned by a different vehicle returns `409 Conflict`. Updating a vehicle while keeping its own `vehicleNumber` is permitted.

---

## 12. Pagination and Filtering

`GET /api/v1/vehicles` supports pagination, sorting, search, and filtering via query parameters:

| Parameter | Default | Description |
|---|---|---|
| `page` | `0` | Zero-based page index |
| `size` | `10` | Page size (clamped safely between `1` and `100`) |
| `sortBy` | `createdAt` | Allowed fields: `id`, `vehicleNumber`, `company`, `type`, `brand`, `model`, `status`, `createdAt`, `updatedAt` |
| `sortDir` | `desc` | Sort direction: `asc` or `desc` |
| `search` | *(optional)* | Case-insensitive partial match against `vehicleNumber` |
| `company` | *(optional)* | Case-insensitive exact filter on `company` |
| `type` | *(optional)* | Case-insensitive exact filter on `type` |
| `brand` | *(optional)* | Case-insensitive exact filter on `brand` |
| `model` | *(optional)* | Case-insensitive exact filter on `model` |
| `status` | *(optional)* | Case-insensitive exact filter on `status` |

**Example Request:**
```http
GET /api/v1/vehicles?page=0&size=10&sortBy=vehicleNumber&sortDir=asc&search=DHAKA&status=ACTIVE
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "Vehicles retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "vehicleNumber": "DHAKA-METRO-GA-1234",
        "company": "Acme Logistics",
        "type": "Sedan",
        "brand": "Toyota",
        "model": "Corolla",
        "status": "ACTIVE",
        "createdAt": "2026-11-25T19:30:00",
        "updatedAt": "2026-11-25T19:30:00"
      }
    ],
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 1,
    "totalPages": 1,
    "last": true
  },
  "timestamp": "2026-11-25T19:30:00"
}
```

---

## 13. Testing Instructions

Tests use an isolated **in-memory H2 database running in MySQL mode** (`src/test/resources/application-test.properties`), so no manually running MySQL instance is required to execute the test suite.

Run all unit and integration tests:

**Windows:**
```powershell
.\mvnw.cmd clean test
```

**macOS / Linux:**
```bash
./mvnw clean test
```

### Test Suite Coverage
- **Unit Tests:**
  - `AuthServiceImplTest` (registration, duplicate email rejection, BCrypt hashing, login, invalid credentials)
  - `VehicleServiceImplTest` (CRUD, duplicate `vehicleNumber` on create & update, not-found handling, pagination specification)
  - `JwtServiceTest` (JWT generation, role claims, validation, expiration, tampering)
  - `StrongPasswordValidatorTest` (password strength boundary cases)
  - `EnvLoaderTest` (`.env` parsing and missing-file resilience)
- **Integration & Contract Tests:**
  - `StarkVmsApplicationTests` (live embedded Tomcat server startup & `/api/v1/health` HTTP verification)
  - `FlywayMigrationTest` (`V1` & `V2` Flyway schema migrations + Hibernate `ddl-auto=validate`)
  - `AuthControllerIntegrationTest` (registration persistence, BCrypt DB check, duplicate conflict, login flow)
  - `VehicleControllerIntegrationTest` (JWT-protected CRUD, validation errors, pagination metadata, search, filters, duplicate rejection)
  - `SecurityAndExceptionHandlingTest` (`401`, `403`, expired/invalid JWTs, role escalation protection, malformed JSON, invalid parameters, `404`/`405`)
  - `OpenApiIntegrationTest` (`/v3/api-docs` contract & `/swagger-ui/index.html` availability)

---

## 14. Swagger Documentation URL

When running in `dev` mode on port `8080`:
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI 3 JSON Specification:** http://localhost:8080/v3/api-docs

To test protected endpoints in Swagger UI:
1. Execute `POST /api/v1/auth/register` or `POST /api/v1/auth/login`.
2. Copy the `token` string from `data.token`.
3. Click the **Authorize** button at the top right of Swagger UI and paste the token (without adding `Bearer `).
4. Execute any `/api/v1/vehicles/**` endpoint directly from the browser.
