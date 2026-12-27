
# ResolveHub

Enterprise IT Service Management and Workflow Automation Platform.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-green)
![Spring Security](https://img.shields.io/badge/Spring%20Security-Enabled-green)
![JWT](https://img.shields.io/badge/JWT-HS256-purple)
![React](https://img.shields.io/badge/React-Frontend-61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-Frontend-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0.39-blue)
![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED)
![Tests](https://img.shields.io/badge/Tests-52%20Passed-brightgreen)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

## Overview

ResolveHub is a Java full-stack application designed to streamline
organizational IT support through centralized ticket management,
role-based access, SLA tracking, and workflow automation.

The project is designed around a layered backend architecture,
relational database integrity, secure authentication,
environment isolation, and containerized development.

The database and authentication foundations are implemented
and verified. Business services, role-based authorization,
frontend integration, and public deployment remain under
active development.

## Technology Stack

### Backend

- Java 21 (compilation target)
- Spring Boot 4.2.1
- Spring MVC
- Spring Security
- Spring OAuth2 Resource Server
- Spring Data JPA
- Hibernate ORM
- Spring Boot Actuator
- JWT authentication
- Maven
- JUnit
- MockMvc

### Frontend

- React
- TypeScript
- Vite
- ESLint
- Node.js 24 LTS

### Database and Infrastructure

- MySQL 8.0.39
- Flyway database migrations
- TiDB Cloud database compatibility
- Docker
- Docker Compose

### Development and Testing Tools

- Eclipse IDE
- Visual Studio Code
- MySQL Workbench
- Postman
- Git
- GitHub

### Planned Integrations

- GitHub Actions
- Vercel frontend hosting
- Render backend hosting
- TiDB Cloud production database

## Implemented Foundation

### Project Initialization

- Spring Boot backend initialization
- React and TypeScript frontend initialization
- Organized project directory structure
- Git and GitHub version control

### Database and Persistence

- Nine relational application tables
- Nine JPA entities
- Nine JPA repositories
- Four version-controlled Flyway migrations
- Default SLA policy reference data
- Separate application and migration database accounts
- Isolated development and testing databases
- Local and TiDB Cloud database compatibility testing
- Automated persistence integration tests
- UTC timestamp handling and verification

### Authentication and Security

- Adaptive PBKDF2-HMAC-SHA256 password hashing
- Opt-in administrator bootstrap
- Email normalization and credential validation
- Stateless JWT authentication
- HS256 token signing and validation
- Thirty-minute access token lifetime
- Spring Security authentication filter chain
- Current-user profile API
- Current account activation and role verification
- Centralized API exception handling
- Standardized authentication error responses
- Account-level, IP-level, and global login rate limiting
- Secure environment-based signing key configuration
- Automated authentication unit and integration tests
- Postman authentication API verification

### Containerized Development

- Multi-stage backend Docker image
- Non-root backend runtime
- Docker Compose development environment
- Persistent MySQL container storage
- Isolated Docker database
- Separate Docker JWT signing secret
- Backend startup and health verification

## Planned Features

- Detailed role-based and resource-level authorization
- User, team, and category administration
- IT support ticket management
- Ticket assignment and priority management
- Ticket lifecycle management
- Automated SLA tracking
- Comments and notifications
- Audit history
- Analytics dashboard
- Frontend authentication and authorization integration
- CI/CD and public cloud deployment

The database and authentication foundations for these modules
are implemented.

Complete business services, frontend screens, and production
deployment remain under development.

## Application Roles

| Role | Intended Responsibility |
|---|---|
| ADMIN | System administration |
| MANAGER | Team and service management |
| AGENT | Ticket handling and resolution |
| EMPLOYEE | Ticket submission and tracking |

The roles are represented within the authentication infrastructure.
Detailed endpoint and resource authorization will be implemented
during the subsequent development milestone.

## Architecture

```mermaid
flowchart TD
    A[React and TypeScript Frontend]
    B[Spring Security Filter Chain]
    C[JWT Authentication]
    D[Spring Boot Controllers]
    E[Business Services]
    F[Spring Data JPA]
    G[(MySQL or TiDB Cloud)]
    H[Flyway Migrations]

    A -. Planned REST API Integration .-> B
    B --> C
    C --> D
    D --> E
    E --> F
    F --> G
    H --> G
```

## Authentication Flow

```mermaid
sequenceDiagram
    participant Client
    participant API as Authentication API
    participant Security as Authentication Manager
    participant DB as MySQL
    participant JWT as JWT Service

    Client->>API: POST /api/v1/auth/login
    API->>Security: Authenticate credentials
    Security->>DB: Load user
    DB-->>Security: User and password hash
    Security-->>API: Verified identity
    API->>JWT: Generate signed access token
    JWT-->>API: JWT
    API-->>Client: Access token and user profile

    Client->>API: GET /api/v1/auth/me with JWT
    API->>JWT: Validate token
    API->>DB: Load current user state
    API-->>Client: Current user profile
```

## Implemented API Endpoints

| Method | Endpoint | Authentication | Purpose |
|---|---|---|---|
| GET | /actuator/health | Public | Application health |
| GET | /actuator/health/liveness | Public | Liveness |
| GET | /actuator/health/readiness | Public | Readiness |
| POST | /api/v1/auth/login | Public | User authentication |
| GET | /api/v1/auth/me | Required | Current user profile |

Protected endpoints require a valid JWT access token supplied
through the HTTP Authorization header.

## Project Structure

```text
ResolveHub/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── Dockerfile
│   ├── .dockerignore
│   └── pom.xml
├── frontend/
├── docs/
│   ├── database-foundation.md
│   └── authentication.md
├── infra/
│   └── mysql/
│       └── init/
│           └── 01-create-users.sh
├── compose.yaml
├── .env.example
├── .gitignore
└── README.md
```

## Local Development

### Prerequisites

- Java 21 or compatible JDK
- Node.js 24 LTS
- MySQL Server
- Git
- Docker Desktop for containerized development
- Postman for manual API verification

### Backend Configuration

Create the local MySQL development database and configure
the application and migration database credentials.

See the [Database Foundation documentation](docs/database-foundation.md)
for database setup instructions.

Configure the following environment variables before starting
the backend:

| Variable | Purpose |
|---|---|
| DB_URL | Application database JDBC URL |
| DB_USERNAME | Application database username |
| DB_PASSWORD | Application database password |
| FLYWAY_USERNAME | Database migration username |
| FLYWAY_PASSWORD | Database migration password |
| RESOLVEHUB_JWT_SECRET | Base64-encoded JWT signing key |
| PORT | Optional backend port |

For local development, the JDBC URL targets
`resolvehub_dev`.

The JWT signing key must contain at least 32 cryptographically
random bytes encoded in Base64.

Do not store actual credentials or signing keys in source code.

### Starting the Backend

After configuring the required environment variables,
run the following from the backend directory on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, run `BackendApplication` through the Eclipse
Spring Boot launch configuration with the same environment
variables.

### Initial Administrator

Administrator bootstrap is disabled by default.

For initial administrator creation, configure:

```text
RESOLVEHUB_BOOTSTRAP_ADMIN_ENABLED
RESOLVEHUB_BOOTSTRAP_ADMIN_EMAIL
RESOLVEHUB_BOOTSTRAP_ADMIN_PASSWORD
```

Enable bootstrap only when initial administrator creation
is required.

Disable bootstrap after successful initialization.

See the [Authentication documentation](docs/authentication.md)
for additional configuration details.

### Frontend

From the frontend directory:

```bash
npm ci
npm run dev
```

The frontend foundation is initialized. Backend authentication
and business feature integration remain under development.

## Docker Quick Start

1. Install and start Docker Desktop.
2. For a new environment, copy `.env.example` to `.env`.
3. Generate three independent, cryptographically random,
   64-character hexadecimal database passwords.
4. Generate a separate JWT signing secret using at least
   32 cryptographically random bytes encoded in Base64.
5. Configure the corresponding variables in the private `.env` file.

### Required Docker Variables

```dotenv
MYSQL_ROOT_PASSWORD=
MYSQL_APP_PASSWORD=
MYSQL_MIGRATION_PASSWORD=
RESOLVEHUB_DOCKER_JWT_SECRET=
```

The values above are intentionally empty placeholders.

For an existing Docker database volume, retain its original
database credentials unless performing a controlled password
rotation.

Validate and start the containers from the project root:

```bash
docker compose config --quiet
docker compose up -d --build
```

Verify the running containers:

```bash
docker compose ps
```

Inspect backend startup logs:

```bash
docker compose logs --tail=60 backend
```

Stop the containers without deleting database data:

```bash
docker compose stop
```

The Docker database is isolated from the host MySQL database.
Database data is stored in a persistent named volume.

Administrator bootstrap is disabled in the default Docker
configuration.

The private `.env` file must never be committed.

## Local URLs

| Service | URL |
|---|---|
| Local backend | http://localhost:8080 |
| Frontend development server | http://localhost:5173 |
| Local backend health | http://localhost:8080/actuator/health |
| Docker backend | http://localhost:8082 |
| Docker backend health | http://localhost:8082/actuator/health |

## Environment Isolation

| Environment | Database |
|---|---|
| Local development | resolvehub_dev |
| Automated testing | resolvehub_test |
| Docker development | resolvehub_docker |
| Planned production | resolvehub_prod |

Separate database configurations and JWT signing secrets
are used across development, testing, and Docker environments.

## Security Design

ResolveHub currently implements:

- Adaptive password hashing with PBKDF2-HMAC-SHA256.
- Signed access tokens using HS256.
- Stateless Bearer-token authentication.
- Issuer, audience, subject, and token expiration validation.
- Database-backed account activation and role verification.
- Generic invalid-credential responses.
- Structured API errors with trace identifiers.
- In-memory login rate limiting.
- Separate application and database migration accounts.
- Environment-based credential and signing-key configuration.

The current rate limiter is designed for a single backend
instance. Distributed rate limiting, trusted proxy handling,
production HTTPS, and frontend CORS configuration require
additional deployment-specific implementation.

Refresh tokens and individual server-side JWT revocation
are not currently implemented.

## Testing

ResolveHub uses automated unit tests, persistence integration
tests, authentication integration tests, and manual API
verification.

### Automated Testing

Before running the complete local test suite, configure:

```text
spring.profiles.active=test
resolvehub.test.database=resolvehub_test
```

Set the application and Flyway JDBC URLs to:

```text
jdbc:mysql://localhost:3306/resolvehub_test
```

Supply the appropriate database credentials through environment
variables.

The test profile contains a dedicated automated-test JWT signing
key that must not be used in development or production.

From the backend directory on Windows:

```powershell
.\mvnw.cmd clean test "-Dspring.profiles.active=test" "-Dresolvehub.test.database=resolvehub_test"
```

### Automated Test Coverage

| Test Class | Result |
|---|---:|
| BackendApplicationTests | 2/2 |
| PersistenceIntegrationTests | 1/1 |
| PasswordConfigTests | 4/4 |
| AdminBootstrapTests | 7/7 |
| UtcTimestampIntegrationTests | 1/1 |
| AuthenticationConfigTests | 6/6 |
| JwtServiceTests | 12/12 |
| LoginRateLimiterTests | 7/7 |
| AuthenticationIntegrationTests | 12/12 |
| Total | 52/52 |

### Postman API Verification

| Scenario | Result |
|---|---|
| Public health endpoint | Passed |
| Successful administrator login | Passed |
| Current user with valid JWT | Passed |
| Missing access token | Passed |
| Invalid credentials | Passed |
| Invalid access token | Passed |

- API verification scenarios: 6/6 passed.
- Scripted Postman assertions: 27/27 passed.

Administrator credentials are stored in Postman Vault.
Temporary access tokens are kept local during testing.

### Latest Verification Results

| Verification | Result |
|---|---|
| Maven clean test | BUILD SUCCESS |
| Automated tests | 52/52 passed |
| Test failures | 0 |
| Test errors | 0 |
| Skipped tests | 0 |
| Flyway migrations | 4/4 validated |
| UTC timestamp integration | Passed |
| Authentication integration | Passed |
| Postman API scenarios | 6/6 passed |
| Postman scripted assertions | 27/27 passed |
| Docker backend image | Successfully built |
| Docker backend startup | Passed |
| Docker backend health | UP |
| TiDB Cloud compatibility | Passed during Day 2 |
| Docker database restart persistence | Passed during Day 2 |

The latest authentication regression tests were executed
against local MySQL on 27 December 2026.

The Day 3 Docker verification covered image rebuilding,
container startup, and application health.

Cloud authentication integration testing remains pending.

## Documentation

- [Database & Persistence Foundation](docs/database-foundation.md)
- [Authentication & Security](docs/authentication.md)

Additional API, authorization, frontend, architecture, and
deployment documentation will be added during subsequent
development milestones.

## Deployment Roadmap

| Component | Target Platform | Status |
|---|---|---|
| Frontend | Vercel | Planned |
| Backend | Render | Planned |
| Database | TiDB Cloud | Planned production deployment |
| CI/CD | GitHub Actions | Planned |

Public production deployment is not yet available.

## Development Status

| Milestone | Status |
|---|---|
| Phase 0 — Project planning and architecture | Completed |
| Day 1 — Project initialization | Completed |
| Day 2 — Database and persistence foundation | Implemented and tested |
| Day 3 — Authentication and JWT security | Implemented and tested |
| Day 4 — Role-based authorization and administration | Planned |
| Ticket management APIs | Planned |
| SLA business services | Planned |
| Frontend integration | Planned |
| Public cloud deployment | Planned |

This project is being developed as part of a 20-day Java
full-stack development sprint.

## Author

**Kaustubh Bhoir**

Java Full Stack Developer Portfolio Project
