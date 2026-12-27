
# ResolveHub — Authentication and Security

## 1. Overview

ResolveHub implements stateless authentication using Spring Security,
adaptive password hashing, and signed JSON Web Tokens (JWT).

The authentication module establishes the security foundation for the
ticket management, team management, SLA tracking, and administrative
features of ResolveHub.

### Technology Stack

- Java 21
- Spring Boot 4.2.1
- Spring Security
- Spring OAuth2 Resource Server
- Spring Data JPA
- Hibernate ORM
- MySQL 8.0
- Flyway
- JUnit
- MockMvc
- Postman
- Docker Compose

## 2. Authentication Architecture

```mermaid
flowchart TD
    A[Client Login Request] --> B[Spring Security Filter Chain]
    B --> C[Authentication Controller]
    C --> D[Login Rate Limiter]
    D --> E[Authentication Service]
    E --> F[Authentication Manager]
    F --> G[User Details Service]
    G --> H[(MySQL Users Table)]
    F --> I[Password Encoder]
    I --> J[Credential Verification]
    J --> K[JWT Service]
    K --> L[Access Token and User Profile]
```

Protected requests are processed using the Spring Security
OAuth2 Resource Server and the ResolveHub JWT authentication converter.

The current user status, role, and team membership are retrieved
from the database during JWT authentication.

## 3. Package Structure

```text
com.resolvehub
├── auth
│   ├── bootstrap
│   │   └── AdminBootstrap.java
│   ├── controller
│   │   └── AuthController.java
│   ├── dto
│   │   ├── LoginRequest.java
│   │   ├── LoginResponse.java
│   │   └── UserResponse.java
│   └── service
│       └── AuthService.java
├── common
│   └── exception
│       ├── ApiError.java
│       ├── GlobalExceptionHandler.java
│       └── LoginRateLimitException.java
└── security
    ├── config
    │   ├── AuthenticationConfig.java
    │   ├── JwtConfig.java
    │   ├── PasswordConfig.java
    │   └── SecurityConfig.java
    ├── handler
    │   └── SecurityErrorHandler.java
    ├── jwt
    │   ├── JwtService.java
    │   └── ResolveHubJwtAuthenticationConverter.java
    ├── principal
    │   ├── UserPrincipal.java
    │   └── ResolveHubUserDetailsService.java
    └── ratelimit
        └── LoginRateLimiter.java
```

## 4. Password Security

ResolveHub uses PBKDF2 with HMAC-SHA256 for adaptive password hashing.

| Property | Configuration |
|---|---|
| Algorithm | PBKDF2-HMAC-SHA256 |
| Iterations | 600,000 |
| Salt length | 16 bytes |
| Encoder identifier | `{pbkdf2-sha256-v1}` |
| Storage | Encoded password hash |

Passwords are never stored as plaintext in the database.

The encoder identifier allows future password-hashing implementations
to be distinguished from existing stored hashes.

The authentication manager erases credentials after successful
authentication.

Password values and password hashes are excluded from authentication
API responses.

## 5. Administrator Bootstrap

ResolveHub provides an opt-in administrator bootstrap mechanism.

Bootstrap is disabled by default and excluded from the test profile.

### Environment Variables

| Variable | Purpose |
|---|---|
| RESOLVEHUB_BOOTSTRAP_ADMIN_ENABLED | Enable administrator bootstrap |
| RESOLVEHUB_BOOTSTRAP_ADMIN_EMAIL | Initial administrator email |
| RESOLVEHUB_BOOTSTRAP_ADMIN_PASSWORD | Initial administrator password |

The bootstrap mechanism:

- Normalizes administrator email addresses.
- Validates administrator credentials.
- Encodes passwords before database persistence.
- Prevents unintended creation of duplicate administrators.
- Rejects conflicting or inactive existing accounts.
- Creates an active administrator when the prerequisites are satisfied.

Administrator bootstrap must be disabled after initialization.

Public user registration is not supported.

## 6. User Roles

ResolveHub defines four application roles.

| Role | Intended responsibility |
|---|---|
| ADMIN | System administration |
| MANAGER | Team supervision |
| AGENT | Ticket resolution |
| EMPLOYEE | Ticket submission and tracking |

The authentication infrastructure exposes roles as Spring Security
authorities using the `ROLE_` prefix.

Endpoint-level and resource-level role-based access control will be
implemented in the subsequent authorization module.

## 7. JWT Configuration

ResolveHub issues signed access tokens using the HS256 algorithm.

| Property | Value |
|---|---|
| Signing algorithm | HS256 |
| Minimum signing key size | 256 bits |
| Signing key encoding | Base64 |
| Issuer | resolvehub |
| Audience | resolvehub-api |
| Access token lifetime | 1800 seconds |
| Session policy | Stateless |

### Token Claims

| Claim | Purpose |
|---|---|
| iss | Token issuer |
| sub | User identifier |
| aud | Intended API audience |
| iat | Issued-at timestamp |
| nbf | Not-before timestamp |
| exp | Expiration timestamp |
| jti | Unique token identifier |

Access tokens do not contain passwords, password hashes, or user roles.

Current user roles, activation status, and team membership are loaded
from the database during authentication.

### Token Validation

The JWT decoder validates:

- Signing algorithm.
- Cryptographic signature.
- Issuer.
- Audience.
- Expiration.
- Not-before timestamp, when present.
- Required issued-at timestamp.
- Subject format.

An invalid, expired, or malformed token is rejected.

A token associated with an inactive or missing user is also rejected.

## 8. Authentication API

Base API path:

```text
/api/v1
```

### 8.1 Login

```http
POST /api/v1/auth/login
Content-Type: application/json
```

Request:

```json
{
  "email": "admin@example.test",
  "password": "<administrator-password>"
}
```

Successful response:

```json
{
  "accessToken": "<signed-access-token>",
  "expiresIn": 1800,
  "user": {
    "id": 1,
    "email": "admin@example.test",
    "fullName": "ResolveHub Administrator",
    "role": "ADMIN",
    "teamId": null
  }
}
```

HTTP status: `200 OK`

Email addresses are normalized before authentication. Passwords are
not normalized or modified.

Successful authentication responses include cache-control protection
to prevent unintended caching.

### 8.2 Get Current User

```http
GET /api/v1/auth/me
Authorization: Bearer <access-token>
```

Successful response:

```json
{
  "id": 1,
  "email": "admin@example.test",
  "fullName": "ResolveHub Administrator",
  "role": "ADMIN",
  "teamId": null
}
```

HTTP status: `200 OK`

### 8.3 Public Health Endpoint

```http
GET /actuator/health
```

Example response:

```json
{
  "status": "UP"
}
```

The health, liveness, and readiness endpoints are publicly accessible.

## 9. Standardized Error Responses

ResolveHub provides structured JSON error responses.

Example:

```json
{
  "code": "INVALID_CREDENTIALS",
  "message": "Invalid email or password",
  "fieldErrors": {},
  "traceId": "<generated-uuid>"
}
```

### Error Codes

| HTTP Status | Error Code |
|---|---|
| 400 | VALIDATION_ERROR |
| 400 | INVALID_REQUEST |
| 400 or other client error | REQUEST_ERROR |
| 401 | INVALID_CREDENTIALS |
| 401 | UNAUTHORIZED |
| 401 | INVALID_TOKEN |
| 403 | ACCESS_DENIED |
| 429 | RATE_LIMIT_EXCEEDED |
| 500 | INTERNAL_ERROR |

Unknown users, incorrect passwords, and inactive accounts receive
the same credential error response.

Trace identifiers help correlate errors with application logs without
exposing internal exception details to API clients.

## 10. Login Rate Limiting

Login attempts are limited using an in-memory fixed-window mechanism.

| Scope | Maximum admitted attempts |
|---|---|
| Normalized email address | 5 |
| Client IP address | 15 |
| Global application | 60 |

Window duration: 60 seconds.

The limiter counts admitted, validated login requests regardless
of whether authentication succeeds.

Requests that exceed the configured limits receive:

```http
HTTP/1.1 429 Too Many Requests
Retry-After: <seconds>
```

The mechanism is synchronized for thread safety within a single
application instance.

It is not a distributed rate limiter and resets when the application
restarts.

For cloud deployment, trusted proxy handling and distributed
rate limiting should be evaluated separately.

## 11. Security Configuration

The security filter chain:

- Uses stateless session management.
- Disables HTTP Basic authentication.
- Disables form-based authentication.
- Disables request caching.
- Permits public login and health endpoints.
- Requires authentication for other requests.
- Uses Spring OAuth2 Resource Server for JWT validation.
- Returns standardized authentication and authorization errors.

CSRF protection is disabled for the current stateless Bearer-token
API design, which does not use browser cookies for authentication.

CORS configuration will be introduced during frontend integration
and deployment preparation.

## 12. UTC Timestamp Handling

Application timestamps are stored using UTC.

Hibernate is configured with:

```yaml
hibernate:
  jdbc:
    time_zone: UTC
  type:
    java_time_use_direct_jdbc: true
```

The UTC timestamp integration test verifies that timestamps written
to MySQL and subsequently reloaded through JPA remain consistent.

## 13. Environment Configuration

| Variable | Purpose |
|---|---|
| DB_URL | Application database JDBC URL |
| DB_USERNAME | Application database username |
| DB_PASSWORD | Application database password |
| FLYWAY_USERNAME | Database migration username |
| FLYWAY_PASSWORD | Database migration password |
| RESOLVEHUB_JWT_SECRET | Runtime JWT signing secret |
| RESOLVEHUB_DOCKER_JWT_SECRET | Docker-specific JWT signing secret |
| PORT | Application server port |

All actual passwords and signing secrets must remain outside
version control.

The Docker `.env` file is ignored by Git. The `.env.example`
file documents required variables without containing credentials.

Separate JWT secrets are used for local development, automated
testing, and Docker.

Production signing secrets must be independently generated
and securely configured during deployment.

The deterministic automated-test signing key must never be
used outside the test environment.

## 14. Environment Isolation

| Environment | Database | Backend address |
|---|---|---|
| Local development | resolvehub_dev | localhost:8080 |
| Automated testing | resolvehub_test | MockMvc |
| Docker | resolvehub_docker | localhost:8082 |
| Production (planned) | resolvehub_prod | Render deployment URL |

Automated authentication integration tests use the local
test database and transactional rollback.

## 15. Automated Test Results

Day 3 regression verification:

```text
Tests run: 52
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

| Test class | Passed |
|---|---:|
| BackendApplicationTests | 2 |
| PersistenceIntegrationTests | 1 |
| PasswordConfigTests | 4 |
| AdminBootstrapTests | 7 |
| UtcTimestampIntegrationTests | 1 |
| AuthenticationConfigTests | 6 |
| JwtServiceTests | 12 |
| LoginRateLimiterTests | 7 |
| AuthenticationIntegrationTests | 12 |
| Total | 52 |

## 16. Postman Verification

A dedicated private ResolveHub workspace and API collection
were configured for manual API testing.

| Request | Expected status | Result |
|---|---|---|
| Health Check | 200 | Passed |
| Admin Login | 200 | Passed |
| Get Current User | 200 | Passed |
| Missing Access Token | 401 | Passed |
| Invalid Credentials | 401 | Passed |
| Invalid Access Token | 401 | Passed |

Total API scenarios passed: 6/6.

Total scripted Postman assertions passed: 27/27.

Administrator credentials are referenced through Postman Vault.

Temporary access tokens are retained locally during API testing
and cleared when testing is completed.

## 17. Docker Compatibility

The backend Docker image was rebuilt successfully with the
authentication implementation and required JWT configuration.

Verification included:

- Docker Compose configuration validation.
- Successful backend image build.
- Healthy MySQL container.
- Successful backend startup.
- Successful health endpoint response on port 8082.

This verification represents a container startup and health
smoke test, not a separate full authentication regression suite.

## 18. Current Limitations and Future Enhancements

- Detailed role-based and resource-level authorization is planned
  for the next module.
- Login rate limiting is currently single-instance and in-memory.
- Fixed-window limits may permit bursts around window boundaries.
- Account-based throttling can temporarily affect legitimate users.
- Refresh tokens are not currently implemented.
- Individual JWT revocation and server-side logout are not implemented.
- Clearing a client-side token does not invalidate it on the server.
- Production HTTPS, trusted proxy configuration, and CORS
  require deployment-specific configuration.
- Cloud authentication integration testing remains pending.
- Frontend authentication integration remains pending.

## 19. Day 3 Completion Summary

Implemented and verified:

- Adaptive password hashing
- Administrator bootstrap
- Stateless authentication
- Signed JWT access tokens
- Current-user API
- Account activation enforcement
- Standardized security error responses
- Login rate limiting
- UTC timestamp handling
- Local automated regression testing
- Postman API verification
- Docker compatibility smoke testing

Branch: `feat/authentication`

Verification date: 27 December 2026.
