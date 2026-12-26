# ResolveHub — Database & Persistence Foundation

## 1. Overview

ResolveHub is an IT service management and support ticket
management platform.

The database foundation provides relational data persistence,
database migrations, SLA tracking, audit logging, notifications,
environment isolation, and containerized development infrastructure.

This document records the implementation and verification
completed during Day 2 of the ResolveHub development plan.

## 2. Technology Stack

| Technology | Version / Purpose |
|---|---|
| Java | Java 21 compilation target |
| Spring Boot | 4.2.1 |
| Spring Data JPA | Repository abstraction |
| Hibernate ORM | Object-relational mapping |
| MySQL | 8.0.39 |
| TiDB Cloud | MySQL-compatible cloud database |
| Flyway | Version-controlled database migrations |
| Maven | Build and dependency management |
| JUnit | Automated testing |
| Docker | Application containerization |
| Docker Compose | Local multi-container environment |

## 3. Database Environments

| Environment | Database | Purpose |
|---|---|---|
| Local development | resolvehub_dev | Daily backend development |
| Local testing | resolvehub_test | Automated integration tests |
| Docker development | resolvehub_docker | Containerized development |
| Cloud production | resolvehub_prod | Planned production deployment |
| Cloud testing | resolvehub_cloud_test | TiDB compatibility testing |

Each environment uses an isolated schema to reduce the risk of
test operations affecting application or production data.

The cloud production schema has been initialized and validated.
Public backend deployment is not yet complete.

## 4. Database Schema

The application contains nine business tables and one
Flyway migration history table.

| Table | Responsibility |
|---|---|
| teams | Support teams |
| users | Application users |
| categories | Ticket classification and default team assignment |
| sla_policies | Priority-based SLA targets |
| tickets | Support ticket records |
| ticket_sla_cycles | SLA lifecycle tracking |
| ticket_comments | Ticket conversation history |
| audit_events | Auditable application activities |
| notifications | User notifications |
| flyway_schema_history | Database migration history |

The schema uses primary keys, foreign keys, uniqueness constraints,
check constraints, and indexes to protect integrity and support
database queries.

The ticket entity also uses optimistic locking to support
concurrent update protection.

Timestamps use UTC conventions.

## 5. Database Migrations

Flyway manages database schema changes.

Migration directory:

backend/src/main/resources/db/migration/

| Version | Description |
|---|---|
| V1 | Create teams and users |
| V2 | Create categories and SLA policies |
| V3 | Create tickets, SLA cycles and comments |
| V4 | Create audit events and notifications |

All four migrations have been successfully applied and verified
in the development, test, Docker, and TiDB Cloud environments.

### Migration rules

- Never modify a migration that has already been applied.
- Introduce schema changes through new numbered migrations.
- Hibernate schema generation must not replace Flyway.
- Hibernate uses schema validation.
- Flyway clean is disabled.
- Database structure must remain consistent across environments.

## 6. Default SLA Policies

| Priority | Target Minutes | Target Hours |
|---|---:|---:|
| P1 | 240 | 4 |
| P2 | 480 | 8 |
| P3 | 1440 | 24 |
| P4 | 4320 | 72 |

These reference records are initialized through Flyway.

SLA lifecycle business logic will be developed in subsequent
implementation phases.

## 7. Persistence Layer

The backend currently contains nine JPA entities and nine
Spring Data JPA repositories.

The persistence layer is organized into domain-oriented packages:

- user
- team
- category
- ticket
- sla
- audit
- notification

Spring Data JPA provides repository support, while Hibernate
handles entity mapping and database persistence.

Application services, controllers, authentication, and additional
business logic will be introduced in subsequent phases.

## 8. Database Security

ResolveHub separates runtime database access from schema
migration access.

| Account | Responsibility | Permissions |
|---|---|---|
| Administrator | Database administration | Administrative privileges |
| Application user | Runtime data operations | SELECT, INSERT, UPDATE, DELETE |
| Migration user | Flyway schema migrations | Full privileges on assigned schema |

The backend does not use the root database account.

Database passwords are supplied using environment variables.
Actual credentials must never be committed to source control.

Cloud database connections use TLS with server identity
verification.

Audit events and ticket comments are designed to be append-only
at the application level. Additional business-level enforcement
will be implemented and tested in later phases.

## 9. Local Development Configuration

Prerequisites:

- Compatible Java JDK
- Maven or the Maven Wrapper
- MySQL Server
- Eclipse IDE or another Java IDE

Create the local development and test schemas, together with
separate application and migration accounts.

Configure the following environment variables in the backend
launch configuration:

| Variable | Purpose |
|---|---|
| DB_URL | JDBC database connection URL |
| DB_USERNAME | Application database username |
| DB_PASSWORD | Application database password |
| FLYWAY_USERNAME | Migration database username |
| FLYWAY_PASSWORD | Migration database password |
| SPRING_FLYWAY_URL | Explicit Flyway URL when required |

Development database URL:

jdbc:mysql://localhost:3306/resolvehub_dev

Test database URL:

jdbc:mysql://localhost:3306/resolvehub_test

Use the Spring test profile and explicitly target the isolated
test database when running integration tests.

The local development backend uses port 8080 by default.

## 10. TiDB Cloud Compatibility

TiDB Cloud was evaluated as the MySQL-compatible database
provider for the planned production environment.

The following items were verified:

- TLS database connectivity.
- Flyway migration compatibility.
- Hibernate schema validation.
- JPA repository persistence operations.
- Foreign key enforcement.
- CHECK constraint enforcement.
- SLA reference data initialization.
- Transaction rollback.
- Separate cloud database permissions.

### CHECK constraint requirement

Before applying migrations to a new TiDB environment, verify
that CHECK constraint enforcement is enabled.

Where supported and permitted, an administrator can enable it:

```sql
SET GLOBAL tidb_enable_check_constraint = ON;
```

Verify the three expected CHECK constraints:

- chk_cycle_number
- chk_cycle_target
- chk_sla_target

An early cloud migration run occurred while CHECK constraint
enforcement was disabled. The three missing constraints were
subsequently restored using administrative SQL.

A separate fresh cloud test schema was then migrated with
CHECK constraints enabled and successfully tested.

Previously applied Flyway migration files were not modified.

Temporary application and migration permissions for the cloud
test schema were revoked after compatibility testing.

## 11. Docker Development Environment

Docker Compose provides an isolated MySQL database and
Spring Boot backend.

### Infrastructure files

- backend/Dockerfile
- backend/.dockerignore
- compose.yaml
- .env.example
- infra/mysql/init/01-create-users.sh

### Docker architecture

```mermaid
flowchart TD
    A[Local Browser] -->|Port 8082| B[Spring Boot Backend]
    B -->|Private Docker Network| C[MySQL 8.0.39]
    C --> D[Persistent MySQL Volume]
    E[Flyway Migrations] --> C
```

The backend uses a multi-stage Docker build:

1. Compile and package the application with Java 21 JDK.
2. Copy the executable JAR into a Java 21 JRE image.
3. Run the application using a non-root system user.

The MySQL container initializes separate application and
migration database users.

Database credentials are loaded from the private .env file.

The MySQL port is not published to the host machine.
The backend is bound to the local host interface on port 8082.

MySQL 8.0.39 is pinned for local compatibility testing.
Production database versions must be evaluated independently.

### Start the Docker environment

Create a private .env file using .env.example as a template.

Generate three independent, cryptographically random,
64-character hexadecimal passwords for the following variables:

- MYSQL_ROOT_PASSWORD
- MYSQL_APP_PASSWORD
- MYSQL_MIGRATION_PASSWORD

The initialization script validates the hexadecimal password
format. Database initialization runs only for a fresh volume.

From the project root:

```bash
docker compose config --quiet
docker compose up -d --build
```

Verify container status:

```bash
docker compose ps
```

View backend logs:

```bash
docker compose logs backend
```

Docker backend health endpoint:

http://localhost:8082/actuator/health

Expected health status:

```json
{
  "status": "UP"
}
```

To stop the containers without deleting persistent data:

```bash
docker compose stop
```

To start the environment again:

```bash
docker compose up -d
```

Do not delete the database volume unless an intentional
database reset is required.

## 12. Automated Testing

The backend includes the following automated tests:

| Test | Responsibility |
|---|---|
| contextLoads | Spring application context initialization |
| flywayMigrationsAreSuccessful | Database migration verification |
| completeTicketPersistenceWorkflow | Repository integration workflow |

Test configuration:

backend/src/test/resources/application-test.properties

Before running tests:

- Ensure the local MySQL Server is running.
- Configure local test database credentials.
- Set datasource and Flyway URLs to resolvehub_test.
- Activate the Spring test profile.
- Set the expected test database to resolvehub_test.

Run the tests from the backend directory through Maven
or the Maven Wrapper:

```bash
mvn clean test
```

Include the required environment variables and use the isolated
test database configuration.

### Final Maven verification

Date: 26 December 2026

| Metric | Result |
|---|---|
| Main source files compiled | 25 |
| Test source files compiled | 2 |
| Java release target | 21 |
| Tests executed | 3 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build duration | 57.138 seconds |
| Build status | SUCCESS |

The persistence workflow test uses transaction rollback to avoid
retaining temporary test records.

## 13. Infrastructure Verification

| Verification | Result |
|---|---|
| Local MySQL connectivity | PASS |
| Local Flyway migrations | PASS |
| JPA repository initialization | PASS |
| Local JUnit integration tests | PASS |
| TiDB Cloud connectivity | PASS |
| Cloud persistence integration test | PASS |
| Cloud foreign key enforcement | PASS |
| Cloud CHECK constraint enforcement | PASS |
| Docker backend image build | PASS |
| Non-root container runtime | PASS |
| Docker MySQL authentication | PASS |
| Docker database permissions | PASS |
| Docker Flyway migrations | PASS |
| Docker backend health endpoint | PASS |
| Docker database restart persistence | PASS |
| Final Maven clean test | PASS |

The Docker database restart test confirmed that four SLA
reference records and all four successful migration records
were retained after restarting the containers.

## 14. Security and Operational Notes

- Never commit the private .env file.
- Commit only the .env.example configuration template.
- Never commit database passwords or private keys.
- Keep local IDE configurations containing credentials private.
- Do not connect automated tests to the production schema.
- Use separate application and migration database accounts.
- Avoid destructive Docker volume cleanup commands.
- Review dependency updates before public deployment.
- Database backups and production monitoring remain future tasks.

Docker Desktop storage was relocated to a secondary drive on
the development machine after the system drive ran out of space.

The first Docker build encountered an input/output error.
A subsequent Java image execution error was resolved by removing
the affected base image, clearing unused build cache, and
downloading fresh image layers.

The final Docker build and container execution were successful.

Mockito dynamic-agent warnings remain a non-blocking maintenance
item for future JDK compatibility.

## 15. Current Implementation Status

Day 2 database and persistence foundation:

- Relational database schema implemented.
- Four Flyway migrations verified.
- Nine JPA entities implemented.
- Nine JPA repositories implemented.
- Local and cloud database compatibility tested.
- Database permissions configured.
- Containerized development environment configured.
- Automated Maven tests passed.

The application is ready for the next development phase.
Public deployment, complete business APIs, authentication,
authorization, frontend integration, and production-readiness
testing remain part of subsequent phases.