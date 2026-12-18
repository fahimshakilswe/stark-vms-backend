# Stark Vehicle Management System (VMS) Backend

A secure, maintainable, RESTful backend service built with Java and Spring Boot for managing user authentication and vehicle fleet records. Designed as an independent API backend for the separate Flutter Web frontend (`stark_vms_frontend`).

---

## 1. Project Overview

**Stark VMS Backend** handles:
- User registration and stateless JWT-based authentication
- BCrypt password hashing and custom password strength validation
- Role-based authorization (`USER`, `ADMIN`)
- Full Vehicle CRUD operations with strict service- and database-level `vehicleNumber` uniqueness enforcement (returns HTTP `409 Conflict`)
- Pagination, sorting, searching, and multi-attribute filtering for vehicle listings
- Centralized, consistent JSON error handling and OpenAPI 3 / Swagger documentation
- Automatic database schema migrations via Flyway (`V1`, `V2`, `V3`)
- Initial seed data initialization for development and reference catalogs (20 fleet vehicles)

---

## 2. Technology Stack

| Category | Technology |
|---|---|
| Language & Runtime | Java 21 (bytecode target; verified on JDK 21 / 26) |
| Framework | Spring Boot 4.2.0 (Spring Framework 7.1.0) |
| Build Tool | Apache Maven (Maven Wrapper `mvnw` / `mvnw.cmd` included) |
| Web & Validation | Spring WebMVC, Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Persistence | Spring Data JPA, Hibernate ORM |
| Database & Migrations | TiDB Cloud Serverless (MySQL 8.0-compatible), MySQL Connector/J, Flyway (`spring-boot-starter-flyway`, `flyway-mysql`) |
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
                 TiDB Cloud (MySQL-compatible)  (Flyway-managed schema & unique constraints)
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
│   │   │   │   ├── DataSeeder.java              # Seeds default users and 20 reference vehicles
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
│   │   │   │   └── Vehicle.java                 # Vehicle entity (11 business fields)
│   │   │   ├── enums/
│   │   │   │   ├── FuelType.java                # OCTANE, PETROL, DIESEL, CNG, LPG, HYBRID, ELECTRIC
│   │   │   │   ├── VehicleStatus.java           # Available, Active, Inactive, Maintence
│   │   │   │   └── VehicleType.java             # CAR, SUV, MICROBUS, VAN, TRUCK, PICKUP, BUS, MOTORCYCLE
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
│   │       └── db/
│   │           ├── migration/
│   │           │   ├── V1__create_users_table.sql
│   │           │   ├── V2__create_vehicles_table.sql
│   │           │   └── V3__update_vehicles_table_schema.sql
│   │           └── mock-data.sql                # 20 mock vehicles SQL seed script
│   └── test/
│       ├── java/com/stark/vms/                  # Unit, integration, security, Flyway & OpenAPI tests (61 tests)
│       └── resources/
│           └── application-test.properties      # Isolated H2 (MySQL mode) test config
├── .dockerignore
├── .env.example
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── mvnw / mvnw.cmd
├── pom.xml
└── README.md
```

---

## 5. Prerequisites

- **Docker & Docker Compose:** Docker Desktop (or Docker Engine + Compose v2)
- **Java Development Kit (JDK):** Version 21 or newer (for local runs without Docker)
- **TiDB Cloud Serverless account** (the project's database) — no local database server required
- **Java Development Kit (JDK):** Version 21 or newer (for local runs without Docker)
- **Maven:** Optional (the Maven Wrapper `./mvnw` / `mvnw.cmd` is included)

---

## 6. Database Setup (TiDB Cloud Serverless)

This project uses **TiDB Cloud Serverless** as its database. TiDB is MySQL 8.0-compatible, so the existing `mysql-connector-j` driver, `flyway-mysql` module, and MySQL-style DDL all work unmodified.

1. In the TiDB Cloud console, open your cluster and copy the connection details from **Connect**.
2. Create the `stark_vms` database (once per cluster):

```sql
CREATE DATABASE IF NOT EXISTS stark_vms
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

3. Schema tables and indexes are then created and version-controlled automatically by **Flyway** on startup via:
   - `src/main/resources/db/migration/V1__create_users_table.sql`
   - `src/main/resources/db/migration/V2__create_vehicles_table.sql`
   - `src/main/resources/db/migration/V3__update_vehicles_table_schema.sql`

4. **Initial Mock Data Seeding:**
   On application startup, `DataSeeder` (`com.stark.vms.config.DataSeeder`) automatically seeds 20 vehicles from the reference catalog and 2 default authentication accounts if the database is empty:
   - **Fleet Manager:** `fleet@stark.com` / `FleetPass123!` (Role `USER`)
   - **System Admin:** `admin@stark.com` / `AdminPass123!` (Role `ADMIN`)
   - **Vehicles (20 reference records):**
     1. `DHA-METRO-GA-11-1001` | CAR | Toyota Corolla Altis | 2022 | Silver | OCTANE | 5 Seats | Rahim Uddin (+8801711000001) | Available
     2. `DHA-METRO-GA-11-1002` | CAR | Honda Civic | 2023 | White | PETROL | 5 Seats | Karim Ahmed (+8801711000002) | Active
     3. `DHA-METRO-GHA-13-2001` | SUV | Toyota Land Cruiser Prado | 2021 | Black | DIESEL | 7 Seats | Jamal Hossain (+8801711000003) | Available
     4. `DHA-METRO-GHA-13-2002` | SUV | Mitsubishi Pajero Sport | 2020 | Pearl White | DIESEL | 7 Seats | Kamal Mia (+8801711000004) | Maintence
     5. `DHA-METRO-CHA-15-3001` | MICROBUS | Toyota HiAce | 2022 | Silver | CNG | 12 Seats | Rafiqul Islam (+8801711000005) | Available
     6. `DHA-METRO-CHA-15-3002` | MICROBUS | Nissan Urvan | 2019 | White | DIESEL | 14 Seats | Shafiqul Alam (+8801711000006) | Active
     7. `DHA-METRO-MA-17-4001` | VAN | Suzuki Every | 2021 | White | LPG | 7 Seats | bellal Hossain (+8801711000007) | Available
     8. `DHA-METRO-TA-19-5001` | TRUCK | Tata LPT 1615 | 2018 | Blue | DIESEL | 3 Seats | Monirul Islam (+8801711000008) | Active
     9. `DHA-METRO-TA-19-5002` | TRUCK | Isuzu NKR | 2020 | White | DIESEL | 3 Seats | Habibur Rahman (+8801711000009) | Available
     10. `DHA-METRO-NA-21-6001` | PICKUP | Mahindra Bolero Pik-Up | 2021 | White | DIESEL | 2 Seats | Sohrab Ali (+8801711000010) | Available
     11. `DHA-METRO-NA-21-6002` | PICKUP | Toyota Hilux | 2023 | Grey | DIESEL | 5 Seats | Anwar Hossain (+8801711000011) | Active
     12. `DHA-METRO-BA-23-7001` | BUS | Hino 1J Plus | 2019 | Green | DIESEL | 40 Seats | Delwar Hossain (+8801711000012) | Available
     13. `DHA-METRO-BA-23-7002` | BUS | Ashok Leyland Viking | 2018 | Blue | CNG | 45 Seats | Mizanur Rahman (+8801711000013) | Maintence
     14. `DHA-METRO-LA-25-8001` | MOTORCYCLE | Yamaha FZ-S V3 | 2023 | Matte Black | OCTANE | 2 Seats | Tanvir Hasan (+8801711000014) | Available
     15. `DHA-METRO-LA-25-8002` | MOTORCYCLE | Bajaj Pulsar 150 | 2022 | Red | PETROL | 2 Seats | Sajid Khan (+8801711000015) | Active
     16. `CTG-METRO-GA-11-9001` | CAR | Toyota Axio Hybrid | 2021 | Pearl | HYBRID | 5 Seats | Faruk Ahmed (+8801711000016) | Available
     17. `CTG-METRO-GA-11-9002` | CAR | Toyota Premio | 2020 | Red Wine | OCTANE | 5 Seats | Nasir Uddin (+8801711000017) | Available
     18. `CTG-METRO-GHA-13-9003` | SUV | Hyundai Tucson | 2023 | Dark Grey | HYBRID | 5 Seats | Imran Hossain (+8801711000018) | Available
     19. `SYL-METRO-GA-11-9004` | CAR | BYD Atto 3 | 2024 | Blue | ELECTRIC | 5 Seats | Zahidul Islam (+8801711000019) | Available
     20. `RAJ-METRO-CHA-15-9005` | MICROBUS | Toyota Noah | 2021 | Black | HYBRID | 8 Seats | Alamin Mia (+8801711000020) | Inactive
   - Alternatively, execute the raw SQL script `src/main/resources/db/mock-data.sql` directly into the database.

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
   | `DB_HOST` | TiDB cluster host | `gateway01.ap-southeast-1.prod.aws.tidbcloud.com` |
   | `DB_PORT` | TiDB port | `4000` |
   | `DB_NAME` | TiDB database name | `stark_vms` |
   | `DB_USERNAME` | TiDB username (`<cluster-prefix>.root`) | `2wX5PAdTSjAHaYv.root` |
   | `DB_PASSWORD` | TiDB password | `your_tidb_password` |
   | `DB_SSL_MODE` | TLS mode; TiDB Serverless requires `REQUIRED` | `REQUIRED` |
   | `JWT_SECRET` | HMAC-SHA signing secret (min 32 bytes) | *(generate random 32+ char key)* |
   | `JWT_EXPIRATION` | Token lifetime in milliseconds (`86400000` = 24h) | `86400000` |
   | `CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins | `*` (dev) / `https://app.example.com` (prod) |
   | `SEEDING_ENABLED` | Enable automatic startup seeding of mock vehicles/users | `true` |
   | `SWAGGER_ENABLED` | Enable Swagger UI / OpenAPI in production profile | `true` (dev) / `false` (prod) |

`EnvLoader` automatically loads `.env` before Spring Boot starts. In containerized/cloud deployments, real OS environment variables take precedence over `.env`. Docker Compose passes the same variables to the container, so both local and containerized runs connect to the same TiDB cluster.

---

## 8. Application Configuration

- **`application.properties`**: Shared base configuration (`spring.profiles.default=dev`, TiDB JDBC settings with `sslMode=REQUIRED`, `spring.jpa.hibernate.ddl-auto=validate`, Flyway enabled, JWT placeholders with no hardcoded secret fallback). `server.port=${PORT:${SERVER_PORT:8080}}` so PaaS platforms (Render, Railway, Heroku) can inject their own `PORT`.
- **`application-dev.properties`**: Enables `DEBUG` logging for `com.stark.vms` and enables Swagger UI / OpenAPI endpoints.
- **`application-prod.properties`**: Requires `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` explicitly from environment variables, hides error stacktraces/messages from container defaults, sets `INFO` logging, and disables Swagger UI unless `SWAGGER_ENABLED=true`.

---

## 9. How to Build and Run the Backend

### Docker (Recommended)

The project includes a multi-stage `Dockerfile` (`maven:3.9-eclipse-temurin-21-alpine` build stage + `eclipse-temurin:21-jre-alpine` runtime stage) and a `docker-compose.yml` with a single `app` service. The database is **not** containerized — the app connects to TiDB Cloud over TLS, so the stack matches production exactly.

1. Ensure `.env` exists in the project root with your TiDB connection details and `JWT_SECRET`.
2. Build the Docker image:
   ```bash
   docker compose build
   ```
3. Start the containers in detached mode:
   ```bash
   docker compose up -d
   ```
4. Verify running containers:
   ```bash
   docker ps
   ```
5. View application logs:
   ```bash
   docker compose logs -f
   ```
6. Stop and remove containers:
   ```bash
   docker compose down
   ```

> [!NOTE]
> `docker compose down` no longer removes a database volume, because the database lives in TiDB Cloud rather than in a container.

**Docker Endpoints:**
- **Backend API Base URL:** `http://localhost:8080/api/v1`
- **Health Check:** `http://localhost:8080/api/v1/health`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI 3 JSON:** `http://localhost:8080/v3/api-docs`

### Deploy to Render

Render builds this repository directly from the existing `Dockerfile` (Runtime: **Docker**). Render's own managed database is **PostgreSQL**, but this backend is MySQL-only (`mysql-connector-j`, `flyway-mysql`, and MySQL-specific `AUTO_INCREMENT` / `ON UPDATE CURRENT_TIMESTAMP` DDL), so point it at an external managed MySQL instance (Aiven, Railway, TiDB Cloud, Clever Cloud, etc.).

1. Create a new **Web Service** → connect this repository → Language: **Docker** → Health Check Path: **`/api/v1/health`**.
2. Add these Environment Variables in Render (Settings → Environment):

   | Key | Value |
   |---|---|
   | `DB_HOST` | your MySQL host, e.g. `mysql-xxxx.aivencloud.com` (never `localhost`, never `db`) |
   | `DB_PORT` | your MySQL port, e.g. `25060` |
   | `DB_NAME` | `stark_vms` (must already exist on the server) |
   | `DB_USERNAME` | your MySQL username |
   | `DB_PASSWORD` | your MySQL password |
   | `JWT_SECRET` | a random 32+ character string |
   | `JWT_EXPIRATION` | `86400000` |
   | `CORS_ALLOWED_ORIGINS` | `*`, or your frontend origin |
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `SEEDING_ENABLED` | `true` (seeds 2 users + 20 vehicles on first boot) |
   | `SWAGGER_ENABLED` | `true` to keep Swagger reachable under the `prod` profile |

3. Do **not** set `SERVER_PORT` or `PORT` — Render injects `PORT` and `server.port=${PORT:${SERVER_PORT:8080}}` binds to it automatically.
4. TiDB Cloud Serverless requires TLS, so also set `SPRING_DATASOURCE_URL` to override the full JDBC URL:
   ```text
   jdbc:mysql://<TIDB_HOST>:4000/stark_vms?sslMode=REQUIRED&serverTimezone=UTC&allowPublicKeyRetrieval=true
   ```
   The default URL in `application.properties` uses `useSSL=false`, which TiDB rejects.
5. `docker-compose.yml` is **not** used by Render (one container per service); it stays for local development only.

#### TiDB Cloud Serverless (used by this project)

The `stark_vms` database is hosted on TiDB Cloud Serverless (MySQL 8.0-compatible). Flyway applies `V1`–`V3` automatically on first boot, then `DataSeeder` inserts 2 users and 20 vehicles.

| Key | Value |
|---|---|
| `DB_HOST` | `<cluster-id>.prod.aws.tidbcloud.com` (e.g. `gateway01.ap-southeast-1.prod.aws.tidbcloud.com`) |
| `DB_PORT` | `4000` |
| `DB_NAME` | `stark_vms` |
| `DB_USERNAME` | `<cluster-prefix>.root` |
| `DB_PASSWORD` | TiDB root password |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://HOST:4000/stark_vms?sslMode=REQUIRED&serverTimezone=UTC&allowPublicKeyRetrieval=true` |

Note: TiDB Serverless supports `AUTO_INCREMENT` and `ON UPDATE CURRENT_TIMESTAMP`, so the existing migration scripts run unmodified.

Resulting URLs: `https://<service-name>.onrender.com/api/v1/health` and `https://<service-name>.onrender.com/swagger-ui.html`.

### Run Locally Without Docker (Development Mode)

Start a TiDB Cloud cluster (or any MySQL-compatible server), configure `.env` with its connection details, then run:

**Windows:**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

### Build & Run Production JAR Locally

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
  "timestamp": "2026-11-27T11:00:00"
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
      "createdAt": "2026-11-27T11:00:00"
    }
  },
  "timestamp": "2026-11-27T11:00:00"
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
  "timestamp": "2026-11-27T11:00:00",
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

## 11. Vehicle Entity & CRUD API Documentation

The vehicle entity model contains 11 fields (the legacy `company` and `type` fields have been removed and replaced):

### Supported Enums

- **VehicleType:** `CAR`, `SUV`, `MICROBUS`, `VAN`, `TRUCK`, `PICKUP`, `BUS`, `MOTORCYCLE`
- **FuelType:** `OCTANE`, `PETROL`, `DIESEL`, `CNG`, `LPG`, `HYBRID`, `ELECTRIC`
- **VehicleStatus:** `Available`, `Active`, `Inactive`, `Maintence`

### Protected Endpoints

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

```json
{
  "vehicleNumber": "DHA-METRO-GA-11-1001",
  "vehicleType": "CAR",
  "brand": "Toyota",
  "model": "Corolla Altis",
  "manufacturingYear": 2022,
  "color": "Silver",
  "fuelType": "OCTANE",
  "seatingCapacity": 5,
  "driverName": "Rahim Uddin",
  "driverPhone": "+8801711000001",
  "status": "Available"
}
```

- **Validation Rules:**
  - `vehicleNumber`: `@NotBlank`, max 50 characters, globally unique
  - `vehicleType`: `@NotNull`, must be one of `CAR`, `SUV`, `MICROBUS`, `VAN`, `TRUCK`, `PICKUP`, `BUS`, `MOTORCYCLE`
  - `brand`: `@NotBlank`, max 50 characters
  - `model`: `@NotBlank`, max 50 characters
  - `manufacturingYear`: `@Min(1900)`, `@Max(2100)`
  - `color`: max 50 characters
  - `fuelType`: `@NotNull`, must be one of `OCTANE`, `PETROL`, `DIESEL`, `CNG`, `LPG`, `HYBRID`, `ELECTRIC`
  - `seatingCapacity`: `@Min(1)`, `@Max(150)`
  - `driverName`: max 100 characters
  - `driverPhone`: max 50 characters
  - `status`: `@NotNull`, must be one of `Available`, `Active`, `Inactive`, `Maintence` (defaults to `Available`)

- **Duplicate Vehicle Number Rule:** Creating a duplicate `vehicleNumber` or updating a vehicle to a `vehicleNumber` owned by another vehicle returns `409 Conflict`. Updating a vehicle while keeping its own `vehicleNumber` is permitted.

---

## 12. Pagination and Filtering

`GET /api/v1/vehicles` supports pagination, sorting, search, and multi-attribute filtering via query parameters:

| Parameter | Default | Description |
|---|---|---|
| `page` | `0` | Zero-based page index (`page=0` is first page) |
| `size` | `10` | Page size (clamped safely between `1` and `100`) |
| `sortBy` | `createdAt` | Allowed fields: `id`, `vehicleNumber`, `vehicleType`, `brand`, `model`, `manufacturingYear`, `color`, `fuelType`, `seatingCapacity`, `driverName`, `driverPhone`, `status`, `createdAt`, `updatedAt` |
| `sortDir` | `desc` | Sort direction: `asc` or `desc` |
| `search` | *(optional)* | Case-insensitive partial match against `vehicleNumber` |
| `vehicleType` | *(optional)* | Exact enum filter (`CAR`, `SUV`, `MICROBUS`, `VAN`, `TRUCK`, `PICKUP`, `BUS`, `MOTORCYCLE`) |
| `brand` | *(optional)* | Case-insensitive exact filter on `brand` |
| `model` | *(optional)* | Case-insensitive exact filter on `model` |
| `fuelType` | *(optional)* | Exact enum filter (`OCTANE`, `PETROL`, `DIESEL`, `CNG`, `LPG`, `HYBRID`, `ELECTRIC`) |
| `status` | *(optional)* | Exact enum filter (`Available`, `Active`, `Inactive`, `Maintence`) |

**Example Request:**
```http
GET /api/v1/vehicles?page=0&size=10&sortBy=vehicleNumber&sortDir=asc&vehicleType=CAR&status=Available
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
        "vehicleNumber": "DHA-METRO-GA-11-1001",
        "vehicleType": "CAR",
        "brand": "Toyota",
        "model": "Corolla Altis",
        "manufacturingYear": 2022,
        "color": "Silver",
        "fuelType": "OCTANE",
        "seatingCapacity": 5,
        "driverName": "Rahim Uddin",
        "driverPhone": "+8801711000001",
        "status": "Available",
        "createdAt": "2026-11-27T11:00:00",
        "updatedAt": "2026-11-27T11:00:00"
      }
    ],
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 20,
    "totalPages": 2,
    "last": false,
    "hasNext": true
  },
  "timestamp": "2026-11-27T11:00:00"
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

### Test Suite Coverage (61 Tests, 0 Failures)
- **Unit Tests:**
  - `AuthServiceImplTest` (registration, duplicate email rejection, BCrypt hashing, login, invalid credentials)
  - `VehicleServiceImplTest` (CRUD, duplicate `vehicleNumber` on create & update, not-found handling, pagination specification)
  - `JwtServiceTest` (JWT generation, role claims, validation, expiration, tampering)
  - `StrongPasswordValidatorTest` (password strength boundary cases)
  - `EnvLoaderTest` (`.env` parsing and missing-file resilience)
  - `DataSeederTest` (verifies 20 mock vehicles and 2 default admin/user seeding)
- **Integration & Contract Tests:**
  - `StarkVmsApplicationTests` (live embedded Tomcat server startup & `/api/v1/health` HTTP verification)
  - `FlywayMigrationTest` (`V1`, `V2`, and `V3` Flyway schema migrations + Hibernate `ddl-auto=validate`)
  - `AuthControllerIntegrationTest` (registration persistence, BCrypt DB check, duplicate conflict, login flow)
  - `VehicleControllerIntegrationTest` (JWT-protected CRUD, validation errors, pagination metadata with `last` and `hasNext`, search, filters, duplicate rejection with HTTP 409)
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
