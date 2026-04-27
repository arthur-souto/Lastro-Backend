# Lastro Backend

REST API backend for the Lastro platform — a B2B SaaS solution for company and employee management built with **Java 21** and **Spring Boot 3.5**.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.5 |
| Security | Spring Security + OAuth2 Resource Server (JWT / RSA) |
| Database | PostgreSQL 16 |
| Migrations | Flyway |
| ORM | Spring Data JPA + Hibernate |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| Build | Maven |
| Containerization | Docker + Docker Compose |

---

## Main Features

### Authentication & Session Management
- Email/password sign-in with RSA-signed JWT tokens
- Token delivered as an `HttpOnly` cookie, with `Authorization: Bearer` header as fallback
- Logout clears the cookie server-side
- Last login timestamp recorded on each successful sign-in

### User Management
- Self-service registration (`/sign-up`)
- Platform roles: `ADMIN` · `RH` · `MANAGER` · `EMPLOYEE` · `GUEST`
- Profile image support and active/inactive status
- Authenticated profile endpoint (`/me`)

### Company (Carrier) Management
- Full company profile: name, CNPJ, fantasy name, phone, WhatsApp, email
- Auto-generated URL slug (collision-safe suffix strategy)
- **3-month free trial** automatically set on company creation
- Company size classification: `1-10` · `11-50` · `51-200` · `201+`
- Subscription plans: `ESSENCIAL` · `PROFISSIONAL` · `PREMIUM` · `ENTERPRISE`

### Fiscal Data
- CNPJ, state and municipal registration, CNAE code
- Tax regime: `SIMPLES` · `LUCRO_PRESUMIDO` · `LUCRO_REAL`

### Proposal Branding & Commercial Defaults
- Custom logo URL, primary color, signature name/title, and closing text
- Default payment terms (days), proposal validity (business days)
- Default margin, insurance, and GR percentages

### Company Members & Granular Permissions
- Many-to-many relationship between users and companies
- Per-member company roles: `OWNER` · `ADMIN` · `COMMERCIAL` · `SELLER` · `OPERATIONAL` · `FINANCIAL`
- Granular per-member permission overrides (null = use role default):
  - `canViewMargin` · `canEditPricing` · `canSendProposal`
  - `canApproveDiscount` · `canAccessReports` · `canManageUsers`
- Company creator is automatically assigned the `OWNER` role

### Structured Error Handling
- Typed exception hierarchy: `BusinessException`, `ConflictException`, `ResourceNotFoundException`, `ValidationException`
- Global exception handler returning consistent JSON error responses

---

## Architecture Overview

```
src/main/java/br/com/lastro/lastro_backend/
├── config/          # Security (JWT, CORS, CSRF), JPA, Swagger
├── controller/      # REST controllers (Auth, Users, Companies)
├── domain/          # JPA entities (User, Company, CompanyMembers)
├── dtos/            # Request / Response DTOs
├── exceptions/      # Business, Conflict, NotFound, Validation exceptions
├── handler/         # Global exception handler
├── repository/      # Spring Data repositories
├── rules/           # Enums: Role, CompanyRole, Plan, SizeRange
├── service/         # Business logic layer
└── utils/           # Converters and helpers
```

---

## API Endpoints

### Auth — `/api/v1/auth`

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/sign-in` | Public | Authenticate and receive JWT cookie |
| `POST` | `/logout` | Public | Clear the session cookie |

### Users — `/api/v1/users`

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/sign-up` | Public | Register a new user |
| `GET` | `/me` | Required | Get the authenticated user's profile |

### Companies — `/api/v1/companies`

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/create-company` | Required | Create a new company |

### API Documentation

Swagger UI is available at:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON schema:

```
http://localhost:8080/v3/api-docs
```

---

## Authentication

The API uses **RSA-signed JWT** tokens. The token is resolved from:

1. `access_token` HTTP cookie (primary)
2. `Authorization: Bearer <token>` header (fallback)

### Roles

| Role | Description |
|---|---|
| `ADMIN` | Full platform access |
| `RH` | HR management access |
| `MANAGER` | Team management access |
| `EMPLOYEE` | Standard employee access |
| `GUEST` | Read-only / limited access |

### Company Roles

`OWNER` · `ADMIN` · `MANAGER` · `EMPLOYEE`

### Plans

`FREE` · `STARTER` · `GROWTH` · `ENTERPRISE`

---

## Getting Started

### Prerequisites

- Java 21
- Maven 3.9+
- Docker & Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/your-org/lastro-backend.git
cd lastro-backend
```

### 2. Generate RSA key pair

```bash
mkdir -p certs

# Generate private key
openssl genrsa -out certs/private.pem 2048

# Convert to PKCS8
openssl pkcs8 -topk8 -inform PEM -outform PEM -nocrypt \
  -in certs/private.pem -out certs/private_pkcs8.pem

# Extract public key
openssl rsa -in certs/private.pem -pubout -out certs/public.pem
```

### 3. Start the database

```bash
docker compose up -d
```

### 4. Configure environment

Copy the example and adjust values as needed:

```bash
cp .env.example .env
```

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/lastro_db` | JDBC connection URL |
| `DB_USERNAME` | `lastro_dev` | Database username |
| `DB_PASSWORD` | `1234` | Database password |
| `JWT_PUBLIC_KEY` | `file:certs/public.pem` | Path to RSA public key |
| `JWT_PRIVATE_KEY` | `file:certs/private_pkcs8.pem` | Path to RSA private key (PKCS8) |
| `INCLUDE_ERROR_DETAILS` | `false` | Expose error details in responses (dev only) |
| `JPA_SHOW_SQL` | `false` | Log SQL statements |

### 5. Run the application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

## Running with Docker

Build and run the full stack:

```bash
docker build -t lastro-backend .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/lastro_db \
  -e DB_USERNAME=lastro_dev \
  -e DB_PASSWORD=1234 \
  -v $(pwd)/certs:/app/certs:ro \
  lastro-backend
```

---

## Database Migrations

Flyway runs automatically on startup. Migration files are located at:

```
src/main/resources/db/migration/
├── V1__initial_auth.schema.sql       # users table
├── V2__insert_admin_user.sql         # default admin seed
└── V3__initial_company_setup.schema.sql  # companies & company_members tables
```

---

## Running Tests

```bash
./mvnw test
```

---

## CORS

In development, the API accepts requests from:

- `http://localhost:3000`
- `http://localhost:5173`

Credentials (cookies) are included in allowed requests.
