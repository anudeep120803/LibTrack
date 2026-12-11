
# System Architecture

## LibTrack — Library Management System

| Document Information | Details |
|----------------------|---------|
| Project | LibTrack |
| Version | 1.0 |
| Author | Patlola Anudeep Reddy |
| Date | December 11, 2026 |
| Architecture | Layered Monolithic Architecture |
| Deployment | Cloud-hosted Full-Stack Application |

---

## 1. Architecture Overview

LibTrack follows a layered monolithic backend architecture
with a separately deployed React frontend and PostgreSQL
database.

The application separates presentation, security, request
handling, business logic and persistence responsibilities.

The backend is packaged and deployed as a single
Spring Boot application.

The architecture is designed to demonstrate maintainable
Java full-stack development without introducing unnecessary
distributed-system complexity.

## 2. High-Level System Architecture

```mermaid
flowchart TD
    U[Administrator / Librarian / Member]
    F[React Frontend - Vercel]
    S[Spring Security and JWT]
    C[REST Controllers]
    B[Business Service Layer]
    R[Spring Data JPA Repositories]
    J[JdbcTemplate]
    D[(Neon PostgreSQL)]
    M[UptimeRobot]

    U --> F
    F -->|HTTPS REST JSON| S

    subgraph Backend[Spring Boot - Render]
        S --> C
        C --> B
        B --> R
        B --> J
    end

    R -->|JDBC| D
    J -->|JDBC| D

    M -. HTTP monitoring .-> F
    M -. Health monitoring .-> S
```

## 3. Architecture Decisions

| Decision | Reason |
|----------|--------|
| Layered monolithic backend | Simpler development, testing and maintenance |
| Separate React frontend | Clear separation of presentation and backend logic |
| REST APIs | Standard communication between frontend and backend |
| PostgreSQL | Relational integrity and transaction support |
| JWT authentication | Stateless API authentication |
| Role-based authorization | Restrict operations according to user responsibilities |
| DTO-based APIs | Separate external API contracts from persistence entities |
| JPA and Hibernate | Simplify relational entity persistence |
| JdbcTemplate | Support explicit SQL queries and aggregation |
| Docker packaging | Provide a consistent backend runtime for deployment |
| Environment variables | Separate credentials and deployment configuration from source code |

## 4. Backend Package Structure

The backend source code is located under:

    backend/src/main/java/com/libtrack/backend/

```text
com.libtrack.backend/
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── repository/
├── security/
└── service/
```

### 4.1 Configuration Layer

Package:

    com.libtrack.backend.config

Responsibilities:

- Spring Security configuration.
- Authentication provider configuration.
- Password encoder configuration.
- JWT encoder and decoder configuration.
- Cross-Origin Resource Sharing configuration.
- Initial role creation.
- Initial administrator creation.

Important classes include:

| Class | Responsibility |
|-------|----------------|
| SecurityConfig | Authentication, authorization and CORS configuration |
| JwtConfig | JWT signing, decoding and validation configuration |
| DataInitializer | Initial roles and administrator initialization |

### 4.2 Controller Layer

Package:

    com.libtrack.backend.controller

Responsibilities:

- Receive HTTP requests.
- Accept request data.
- Trigger request validation where applicable.
- Delegate business operations to services.
- Return HTTP responses.
- Expose REST API endpoints.

Controllers should not contain unnecessary
persistence or business logic.

Controller responsibilities include authentication,
catalog management, administration, inventory,
loan operations and dashboard reporting.

### 4.3 Service Layer

Package:

    com.libtrack.backend.service

Responsibilities:

- Implement application business rules.
- Coordinate repository operations.
- Validate borrowing eligibility.
- Manage book and inventory operations.
- Process transactional borrowing and returns.
- Prepare dashboard information.
- Coordinate entity-to-DTO conversion where applicable.

The service layer separates business logic from
HTTP request handling and database persistence.

### 4.4 Repository Layer

Package:

    com.libtrack.backend.repository

Responsibilities:

- Retrieve persisted entities.
- Save new and updated entities.
- Execute database queries.
- Support searching and pagination.
- Perform existence checks.
- Retrieve related records.

Spring Data JPA supports entity-based persistence.

JdbcTemplate supports SQL queries and aggregation,
including dashboard reporting.

### 4.5 Entity Layer

Package:

    com.libtrack.backend.entity

The application contains seven entity classes.

| Entity | Responsibility |
|--------|----------------|
| User | User account and account status |
| Role | Application role |
| Book | Book catalog record |
| Author | Book author information |
| Category | Book classification |
| BookCopy | Individual physical inventory record |
| Loan | Borrowing and returning transaction |

The entity package also contains two status enums.

| Enum | Responsibility |
|------|----------------|
| BookCopyStatus | Physical-copy lifecycle states |
| LoanStatus | Loan lifecycle states |

Many-to-many relationships use relational join tables,
resulting in ten database tables.

### 4.6 DTO Layer

Package:

    com.libtrack.backend.dto

DTO stands for Data Transfer Object.

DTOs define the information exchanged between
application components and API consumers.

Benefits include:

- Explicit request and response structures.
- Separation of API contracts from entity mappings.
- Request validation.
- Reduced exposure of internal fields.
- Improved maintainability.

Sensitive information, including password hashes,
must not be included in public API responses.

### 4.7 Security Layer

Package:

    com.libtrack.backend.security

Responsibilities include:

- Loading application user information for authentication.
- Supporting JWT-related authentication operations.
- Validating account status.
- Integrating application-specific security rules
  with Spring Security.

The application uses Spring Security's OAuth2
Resource Server support for JWT validation.

### 4.8 Exception Layer

Package:

    com.libtrack.backend.exception

Responsibilities:

- Centralized application exception handling.
- Meaningful API error responses.
- Validation error handling.
- Business-rule violation handling.
- Database integrity exception handling.
- Applicable concurrency conflict handling.

Centralized exception handling reduces duplicated
error-handling logic across controllers.

## 5. Application Request Lifecycle

```mermaid
sequenceDiagram
    participant Browser as React Frontend
    participant Security as Spring Security
    participant Controller as REST Controller
    participant Service as Service Layer
    participant Repository as Repository
    participant DB as PostgreSQL

    Browser->>Security: HTTP request with JWT if required
    Security->>Security: Authentication and authorization

    alt Request permitted
        Security->>Controller: Forward request
        Controller->>Service: Execute operation
        Service->>Repository: Retrieve or update data
        Repository->>DB: Database operation
        DB-->>Repository: Result
        Repository-->>Service: Persistence result
        Service-->>Controller: Business result
        Controller-->>Browser: HTTP response
    else Authentication or permission failure
        Security-->>Browser: HTTP 401 or 403
    end
```

Public endpoints do not require an authenticated user.

Protected endpoints require valid authentication
and the appropriate permissions.

## 6. Authentication Architecture

### 6.1 Login Process

```mermaid
sequenceDiagram
    participant U as User
    participant F as React Frontend
    participant A as Authentication API
    participant M as Authentication Manager
    participant D as UserDetailsService
    participant DB as PostgreSQL
    participant J as JWT Encoder

    U->>F: Enter email and password
    F->>A: POST /api/v1/auth/login
    A->>M: Authenticate credentials
    M->>D: Load user by email
    D->>DB: Retrieve user and roles
    DB-->>D: Account information
    D-->>M: UserDetails
    M->>M: Verify BCrypt password and account status

    alt Valid credentials
        M-->>A: Authentication successful
        A->>J: Generate signed JWT
        J-->>A: Access token
        A-->>F: Authentication response
        F-->>U: Open authorized workspace
    else Invalid credentials
        M-->>A: Authentication rejected
        A-->>F: Authentication error
    end
```

### 6.2 Password Security

Passwords are stored using BCrypt password hashing.

BCrypt is a one-way password hashing algorithm that
uses salts and a configurable computational cost.

During login, the submitted password is checked
against the stored password hash.

The original password is not recovered from the hash.

### 6.3 JWT Configuration

The application uses HS256 for JWT signing.

The signing secret:

- Is supplied through the JWT_SECRET environment variable.
- Is encoded using standard Base64.
- Must contain at least 32 bytes after decoding.
- Must remain private.

The configured token lifetime is 1800 seconds,
subject to application environment configuration.

JWT validation includes:

- Signature verification.
- Expiration validation.
- Issuer validation.
- Application account-status validation.

JWT payloads are not encrypted by default.

Passwords and other confidential information must
not be included in token claims.

### 6.4 Protected Request Flow

```mermaid
flowchart TD
    A[Protected API Request]
    B{Valid JWT?}
    C{Valid account status?}
    D{Required permissions?}
    E[Execute requested operation]
    F[401 Unauthorized]
    G[403 Forbidden]

    A --> B
    B -->|No| F
    B -->|Yes| C
    C -->|No| F
    C -->|Yes| D
    D -->|No| G
    D -->|Yes| E
```

Spring Security validates the request before
protected controller operations are executed.

## 7. Authorization Architecture

LibTrack implements three application roles:

- ADMIN
- LIBRARIAN
- MEMBER

JWT role claims are converted into Spring Security
authorities using the ROLE_ prefix.

For example:

    ADMIN -> ROLE_ADMIN

This allows role-based authorization checks using
Spring Security's role-matching functions.

### Permission Model

| Operation | ADMIN | LIBRARIAN | MEMBER |
|-----------|:-----:|:---------:|:------:|
| Browse catalog | Yes | Yes | Yes |
| Manage catalog | Yes | Yes | No |
| Manage physical inventory | Yes | Yes | No |
| Issue and return books | Yes | Yes | No |
| Staff dashboard | Yes | Yes | No |
| Manage users | Yes | No | No |
| Create librarians | Yes | No | No |
| Member dashboard | No | No | Yes |
| Personal loan history | No | No | Yes |

Frontend navigation reflects user permissions.

Backend authorization remains the authoritative
access-control mechanism.

## 8. Book Borrowing Architecture

Book borrowing involves coordinated changes to
loan and physical-copy records.

```mermaid
flowchart TD
    A[Staff requests book issue]
    B[Validate member account]
    C[Retrieve physical copy]
    D{Copy available?}
    E[Create loan record]
    F[Calculate due date]
    G[Mark copy as BORROWED]
    H[Commit transaction]
    I[Return success]
    J[Reject operation]

    A --> B
    B -->|Eligible| C
    B -->|Ineligible| J
    C --> D
    D -->|No| J
    D -->|Yes| E
    E --> F
    F --> G
    G --> H
    H --> I
```

The diagram represents the logical borrowing workflow,
not the exact statement order in the service method.

### 8.1 Transaction Management

Borrowing requires the loan record and physical-copy
status to remain consistent.

Transactional execution ensures that participating
database changes are committed together.

If a qualifying failure occurs, the transaction
is rolled back instead of leaving partial updates.

### 8.2 Optimistic Locking

Optimistic locking protects applicable concurrent
entity updates using a version field.

When two transactions attempt to modify the same
versioned record, a stale update can be detected
and rejected.

### 8.3 Database-Level Protection

The database constraints script defines a partial
unique index:

    loans_one_active_copy

The intended rule is that a physical book copy
cannot have multiple active BORROWED loans.

The deployment procedure must apply and verify
this index in the target database.

Service validation, transaction management,
optimistic locking and database constraints
provide complementary integrity protections.

## 9. Book Return Architecture

```mermaid
flowchart TD
    A[Staff requests book return]
    B[Retrieve loan record]
    C{Valid active loan?}
    D[Record return timestamp]
    E[Mark loan as returned]
    F[Restore physical-copy availability]
    G[Commit transaction]
    H[Reject operation]

    A --> B
    B --> C
    C -->|No| H
    C -->|Yes| D
    D --> E
    E --> F
    F --> G
```

Returning a physical copy does not remove its
historical borrowing record.

The loan history remains available for reporting
and member-specific borrowing history.

## 10. Frontend Architecture

The React frontend is maintained under:

    frontend/

Its responsibilities include:

- User authentication interfaces.
- Role-specific application navigation.
- Dashboard presentation.
- Book catalog management.
- Author and category management.
- Book relationship management.
- Physical inventory interfaces.
- Loan management interfaces.
- User management.
- Personal borrowing history.

### 10.1 Frontend Communication

Axios is used to communicate with backend REST APIs.

The shared API client is located at:

    frontend/src/api/axiosClient.js

The base URL is configured through:

    VITE_API_BASE_URL

The request interceptor attaches the user's JWT
to applicable API requests.

The response interceptor handles unauthorized
responses by clearing invalid authentication and
notifying the frontend application.

### 10.2 Routing

React Router manages frontend navigation.

The Vercel rewrite configuration supports
client-side routes when opening or refreshing
application pages directly.

Configuration file:

    frontend/vercel.json

### 10.3 Cross-Origin Communication

The frontend and backend are hosted on different
origins.

Spring Security uses a configurable CORS policy
to permit intended frontend origins.

Environment variable:

    APP_CORS_ALLOWED_ORIGINS

CORS is not a substitute for authentication
or backend authorization.

## 11. Database Architecture

PostgreSQL stores application data in ten tables.

```text
users
roles
user_roles
books
authors
categories
book_authors
book_categories
book_copies
loans
```

The data model separates catalog records from
individual physical inventory.

This supports multiple physical copies of the
same book title, independent availability
tracking and historical loan records.

Detailed database relationships are described in
[Database Design](DATABASE_DESIGN.md).

## 12. Dashboard Architecture

The application provides separate staff and member
dashboard endpoints.

Staff dashboard:

    GET /api/v1/dashboard/staff

Member dashboard:

    GET /api/v1/dashboard/member

The staff dashboard aggregates library-wide
information, including inventory and loan statistics.

The member dashboard retrieves information
associated with the authenticated member.

JdbcTemplate supports SQL-based dashboard
aggregation and reporting.

## 13. Deployment Architecture

```mermaid
flowchart TD
    G[GitHub Repository]
    CI[GitHub Actions]
    V[Vercel - React Frontend]
    R[Render - Spring Boot Docker Container]
    N[(Neon PostgreSQL)]
    U[UptimeRobot]

    G --> CI
    G --> V
    G --> R

    V -->|HTTPS REST API| R
    R -->|Secure JDBC| N

    U -. HTTP monitoring .-> V
    U -. Health monitoring .-> R
```

### Deployment Components

| Component | Hosting Platform |
|-----------|------------------|
| Frontend | Vercel |
| Backend | Render |
| Database | Neon |
| Source code | GitHub |
| Regression testing | GitHub Actions |
| Availability monitoring | UptimeRobot |

Production credentials and signing secrets are
configured outside source code.

GitHub Actions performs regression verification.

Platform deployments are configured separately
from the CI workflow.

## 14. Testing Architecture

The backend uses:

- JUnit for automated testing.
- Mockito for dependency mocking.
- MockMvc for HTTP controller verification.
- Spring Security testing support.

The configured GitHub Actions regression suite
reported the following results on December 11, 2026.

| Metric | Result |
|--------|--------|
| Tests executed | 168 |
| Tests passed | 168 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build result | SUCCESS |

The frontend lint and production build checks
also passed.

Production verification included selected
authentication, authorization, catalog,
inventory and borrowing workflows.

These results do not establish complete
application or security test coverage.

## 15. Architectural Limitations and Trade-Offs

The current design intentionally avoids unnecessary
distributed-service complexity.

Known limitations include:

- A single deployable backend application.
- Free-tier hosting resource limitations.
- Potential backend cold-start delays.
- No guaranteed production availability SLA.
- Limited demonstrated concurrency testing.
- Custom SQL index setup as a deployment step.
- No dedicated distributed cache.
- No dedicated message queue infrastructure.
- HTTP availability monitoring rather than
  comprehensive application observability.

Future improvements should be driven by actual
application requirements.

## 16. Related Documentation

- [Software Requirements Specification](SRS.md)
- [Database Design](DATABASE_DESIGN.md)
- [REST API Documentation](API_DOCUMENTATION.md)
- [Testing Documentation](TESTING.md)
- [Deployment Documentation](DEPLOYMENT.md)
- [Project README](../README.md)

---

Prepared by Patlola Anudeep Reddy.

Document version: 1.0
