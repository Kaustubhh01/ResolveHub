# ResolveHub

Enterprise IT Service Management and Workflow Automation Platform.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-green)
![React](https://img.shields.io/badge/React-Frontend-61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-Frontend-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0.39-blue)
![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

## Overview

ResolveHub is a Java full-stack application designed to streamline
organizational IT support through centralized ticket management,
role-based access, SLA tracking, and workflow automation.

The project is designed around a layered backend architecture,
relational database integrity, secure configuration, and
containerized development.

## Technology Stack

### Backend

- Java 21 (compilation target)
- Spring Boot 4.2.1
- Spring MVC
- Spring Data JPA
- Hibernate ORM
- Spring Boot Actuator
- Maven
- JUnit

### Frontend

- React
- TypeScript
- Vite
- ESLint
- Node.js 24 LTS

### Database and Infrastructure

- MySQL 8.0.39
- Flyway database migrations
- TiDB Cloud compatibility
- Docker
- Docker Compose

### Planned Integrations

- Spring Security and JWT
- GitHub Actions
- Vercel frontend hosting
- Render backend hosting
- TiDB Cloud production database

## Implemented Foundation

- Spring Boot backend initialization
- React and TypeScript frontend initialization
- Nine relational application tables
- Nine JPA entities
- Nine JPA repositories
- Four version-controlled Flyway migrations
- Default SLA policy reference data
- Separate application and migration database accounts
- Isolated development and testing databases
- Local and TiDB Cloud database compatibility testing
- Multi-stage backend Docker image
- Docker Compose development environment
- Persistent MySQL container storage
- Automated persistence integration tests

## Planned Features

- Role-based authentication and authorization
- IT support ticket management
- Ticket assignment and priority management
- Automated SLA tracking
- Notifications and audit history
- Analytics dashboard
- Administration module

The database foundation for these modules is implemented.
Complete business services, APIs, and user interfaces remain
under development.

## Architecture

```mermaid
flowchart TD
    A[React and TypeScript Frontend]
    B[Spring Boot Backend]
    C[Spring Data JPA]
    D[(MySQL or TiDB Cloud)]
    E[Flyway Migrations]

    A -. Planned REST API Integration .-> B
    B --> C
    C --> D
    E --> D
```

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
│   └── database-foundation.md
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

### Backend

Create the local MySQL development database and configure
the application and migration database credentials.

See the [Database Foundation documentation](docs/database-foundation.md)
for database configuration and environment variables.

From the backend directory on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

### Frontend

From the frontend directory:

```bash
npm ci
npm run dev
```

## Docker Quick Start

1. Install and start Docker Desktop.
2. Copy `.env.example` to `.env`.
3. Generate three independent, cryptographically random,
   64-character hexadecimal database passwords.
4. Configure the corresponding variables in `.env`.
5. Run the following commands from the project root:

```bash
docker compose config --quiet
docker compose up -d --build
```

Verify the running containers:

```bash
docker compose ps
```

Stop the containers without deleting database data:

```bash
docker compose stop
```

The Docker database is isolated from the host MySQL database.
Database data is stored in a persistent named volume.

The private `.env` file must never be committed.

## Local URLs

| Service | URL |
|---|---|
| Local backend | http://localhost:8080 |
| Frontend development server | http://localhost:5173 |
| Local backend health | http://localhost:8080/actuator/health |
| Docker backend | http://localhost:8082 |
| Docker backend health | http://localhost:8082/actuator/health |

## Testing

ResolveHub uses an isolated test database for automated
persistence integration testing.

Before running tests, configure the test profile, local
database credentials, datasource URL, and Flyway URL to target
`resolvehub_test`.

From the backend directory:

```powershell
.\mvnw.cmd clean test
```

### Latest Verification Results

| Verification | Result |
|---|---|
| Maven clean test | BUILD SUCCESS |
| Automated tests | 3/3 passed |
| Test failures | 0 |
| Test errors | 0 |
| Flyway migrations | 4/4 successful |
| TiDB Cloud compatibility | Passed |
| Docker backend image | Successfully built |
| Docker backend health | UP |
| Docker database restart persistence | Passed |

Verification date: 26 December 2026.

## Documentation

- [Database & Persistence Foundation](docs/database-foundation.md)

Additional architecture, API, security, and deployment
documentation will be added during subsequent development phases.

## Development Status

| Milestone | Status |
|---|---|
| Phase 0 — Project planning and architecture | Completed |
| Day 1 — Project initialization | Completed |
| Day 2 — Database and persistence foundation | Implemented and tested |
| Authentication and authorization | Planned |
| Ticket management APIs | Planned |
| SLA business services | Planned |
| Frontend integration | Planned |
| Public cloud deployment | Planned |

This project is being developed as part of a 20-day Java
full-stack development sprint.

## Author

**Kaustubh Bhoir**

Java Full Stack Developer Portfolio Project