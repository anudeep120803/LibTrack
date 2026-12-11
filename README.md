
# LibTrack — Library Management System

A full-stack library management application built with Java,
Spring Boot, React and PostgreSQL.

LibTrack manages book catalogs, physical inventory, library
members, borrowing, returns and operational reporting through
secure, role-based workspaces.

The application is deployed to the cloud and includes automated
regression testing and HTTP availability monitoring.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-green)
![React](https://img.shields.io/badge/Frontend-React-blue)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-336791)
![Tests](https://img.shields.io/badge/Regression%20Tests-168%20Passed-brightgreen)
![CI](https://github.com/anudeep120803/LibTrack/actions/workflows/ci.yml/badge.svg)

## Live Application

| Resource | Link |
|---|---|
| Live Application | [Open LibTrack](https://libtrack-nu.vercel.app) |
| Backend Health API | [Check Backend](https://libtrack-backend-f50n.onrender.com/api/v1/health) |
| Source Code | [GitHub Repository](https://github.com/anudeep120803/LibTrack) |
| CI Results | [GitHub Actions](https://github.com/anudeep120803/LibTrack/actions) |

Visitors can register a member account to explore the
catalog, book availability and personal member workspace.

Administrator and librarian credentials are kept private
to protect application data.

The application uses free-tier hosting. Initial backend
requests may experience a cold-start delay.

## Project Highlights

| Metric | Value |
|---|---|
| Application Roles | 3 |
| REST Controllers | 11 |
| Distinct REST API Operations | 36 |
| Database Tables | 10 |
| Database Columns | 37 |
| Database Indexes | 17 |
| Automated Regression Tests Passed | 168 |
| Technical Documentation Files | 6 |

The automated regression results were recorded on
December 11, 2026.

## Application Screenshots

### Administrator Dashboard

Library-wide statistics, inventory availability,
member counts and circulation reporting.

![Administrator Dashboard](docs/screenshots/admin-dashboard.png)

### Book Catalog

Book management with searching, sorting, pagination
and availability checking.

![Book Catalog](docs/screenshots/book-catalog.png)

### Physical Inventory

Individual physical copies with unique identification
codes and inventory statuses.

![Physical Inventory](docs/screenshots/inventory.png)

### Loan Management

Staff-managed book issuing, returns, due dates
and historical borrowing records.

![Loan Management](docs/screenshots/loans.png)

### User Administration

Administrator-only account management,
librarian creation and account-status controls.

![User Administration](docs/screenshots/user-management.png)

### Librarian Workspace

Role-specific access to catalog management,
inventory and circulation operations.

![Librarian Dashboard](docs/screenshots/librarian-dashboard.png)

### Member Workspace

Personal borrowing statistics, active loans,
returned books and due dates.

![Member Dashboard](docs/screenshots/member-dashboard.png)

### Authentication

Login interface with member registration support.

![Login Page](docs/screenshots/login.png)

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, JavaScript, Vite, Tailwind CSS |
| Frontend Libraries | Axios, React Router, Lucide React, Recharts |
| Backend | Java 21, Spring Boot 4.2.0 |
| Security | Spring Security, JWT, BCrypt |
| Persistence | Spring Data JPA, Hibernate |
| SQL Reporting | Spring JdbcTemplate |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation |
| Automated Testing | JUnit, Mockito, MockMvc |
| API Testing | Postman |
| Build Tools | Maven, npm |
| Version Control | Git, GitHub |
| Continuous Integration | GitHub Actions |
| Container Packaging | Docker |
| Frontend Hosting | Vercel |
| Backend Hosting | Render |
| Database Hosting | Neon |
| Availability Monitoring | UptimeRobot |

## Key Features

### Authentication and Authorization

- Member registration and login.
- Stateless JWT authentication.
- HS256 token signing and verification.
- BCrypt password hashing.
- Role-based access control.
- ADMIN, LIBRARIAN and MEMBER roles.
- Account-status validation.
- Configurable CORS origins.
- Environment-based secret management.

### User Administration

- Administrator-only user management.
- Librarian account creation.
- Enable and disable user accounts.
- Administrator account protection.
- User searching, filtering, sorting and pagination.
- Staff member lookup for borrowing operations.

### Book Catalog

- Book creation, retrieval, updating and deletion.
- ISBN validation and duplicate protection.
- Searching by title or ISBN.
- Server-side pagination and sorting.
- Author and category management.
- Many-to-many book-author relationships.
- Many-to-many book-category relationships.

### Physical Inventory

- Separate catalog titles and physical book copies.
- Unique identification codes for physical copies.
- Book availability statistics.
- AVAILABLE, BORROWED, MAINTENANCE and LOST states.
- Optimistic locking using JPA version fields.
- Relational integrity and deletion protection.

### Borrowing and Returning

- Staff-managed book issuing and returning.
- Enabled-member validation.
- Automatic 14-day borrowing period.
- Transactional borrowing and return operations.
- Automatic physical-copy status updates.
- Protection against duplicate active loans.
- Member-specific borrowing history.
- Overdue loan detection.
- Database-level active-loan uniqueness.

### Dashboard Reporting

- Administrator and librarian dashboards.
- Member-specific dashboards.
- Library catalog and inventory statistics.
- Active, returned and overdue loan statistics.
- Member account statistics.
- Recent personal borrowing history.
- SQL aggregation using JdbcTemplate.

### Frontend

- Role-specific navigation and workspaces.
- Authentication and registration interfaces.
- Catalog and inventory management interfaces.
- Loan and user management interfaces.
- Loading, validation and error handling.
- Automatic handling of invalid authentication.
- React Router client-side navigation.

## Role-Based Access Control

| Feature | ADMIN | LIBRARIAN | MEMBER |
|---|:---:|:---:|:---:|
| Browse catalog | Yes | Yes | Yes |
| Check availability | Yes | Yes | Yes |
| Manage books | Yes | Yes | No |
| Manage authors and categories | Yes | Yes | No |
| Manage book relationships | Yes | Yes | No |
| Manage physical inventory | Yes | Yes | No |
| Issue and return books | Yes | Yes | No |
| View all loans | Yes | Yes | No |
| Staff dashboard | Yes | Yes | No |
| Manage users | Yes | No | No |
| Create librarians | Yes | No | No |
| Personal borrowing history | No | No | Yes |
| Member dashboard | No | No | Yes |

Selected catalog endpoints are also publicly accessible.

Backend authorization is enforced by Spring Security.
Frontend navigation is not treated as a security boundary.

## System Architecture

LibTrack follows a layered monolithic backend architecture
with a separately deployed React frontend and PostgreSQL
database.

```mermaid
flowchart TD
    U[User Browser]
    F[React Frontend - Vercel]

    U --> F
    F -->|HTTPS REST API and JWT| S

    subgraph Backend["Spring Boot - Render"]
        S[Spring Security]
        C[REST Controllers]
        B[Service Layer]
        R[Spring Data JPA]
        J[JdbcTemplate]

        S --> C
        C --> B
        B --> R
        B --> J
    end

    D[(Neon PostgreSQL)]
    R -->|JDBC| D
    J -->|JDBC| D
```

### Backend Responsibilities

| Package | Responsibility |
|---|---|
| config | Application and security configuration |
| controller | HTTP request handling |
| dto | API request and response models |
| entity | Relational domain models |
| exception | Centralized error handling |
| repository | Database access |
| security | Authentication and account validation |
| service | Business rules and transactions |

## Database Design

The application uses ten relational database tables.

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : assigned
    BOOKS ||--o{ BOOK_AUTHORS : has
    AUTHORS ||--o{ BOOK_AUTHORS : writes
    BOOKS ||--o{ BOOK_CATEGORIES : classified
    CATEGORIES ||--o{ BOOK_CATEGORIES : groups
    BOOKS ||--o{ BOOK_COPIES : contains
    USERS ||--o{ LOANS : borrows
    BOOK_COPIES ||--o{ LOANS : history
```

### Database Tables

| Table | Responsibility |
|---|---|
| users | User accounts and account status |
| roles | Application roles |
| user_roles | User-to-role associations |
| books | Book catalog records |
| authors | Author information |
| categories | Catalog classifications |
| book_authors | Book-to-author associations |
| book_categories | Book-to-category associations |
| book_copies | Individual physical copies |
| loans | Borrowing and return transactions |

### Database Integrity

The production database includes primary keys,
foreign keys, unique constraints, check constraints
and two additional custom PostgreSQL indexes.

Case-insensitive category uniqueness:

```sql
CREATE UNIQUE INDEX IF NOT EXISTS categories_name_ci_unique
ON public.categories (LOWER(name));
```

One active loan per physical copy:

```sql
CREATE UNIQUE INDEX IF NOT EXISTS loans_one_active_copy
ON public.loans (book_copy_id)
WHERE status = 'BORROWED';
```

Both custom indexes were verified in the production
Neon database.

The SQL script is maintained in:

[database/constraints.sql](database/constraints.sql)

### Transaction and Concurrency Protection

Borrowing and returning operations coordinate loan
and inventory updates within database transactions.

Optimistic locking and database-level uniqueness
provide complementary protection against conflicting
updates and duplicate active loans.

## REST API Overview

The backend contains 11 REST controllers and
36 distinct HTTP method and path combinations.

### Base URLs

Production:

    https://libtrack-backend-f50n.onrender.com/api/v1

Local:

    http://localhost:8080/api/v1

### Selected Endpoints

| Method | Endpoint | Access |
|---|---|---|
| GET | /health | Public |
| POST | /auth/register | Public |
| POST | /auth/login | Public |
| GET | /books | Public |
| GET | /books/{id} | Public |
| POST | /books | Staff |
| PUT | /books/{id} | Staff |
| DELETE | /books/{id} | Staff |
| GET | /authors | Public |
| GET | /categories | Public |
| GET | /books/{id}/relationships | Public |
| PUT | /books/{id}/relationships | Staff |
| GET | /admin/users | ADMIN |
| POST | /admin/librarians | ADMIN |
| PATCH | /admin/users/{id}/status | ADMIN |
| GET | /members | Staff |
| POST | /inventory/copies | Staff |
| GET | /books/{bookId}/availability | Public |
| POST | /loans | Staff |
| PATCH | /loans/{id}/return | Staff |
| GET | /loans | Staff |
| GET | /loans/me | MEMBER |
| GET | /dashboard/staff | Staff |
| GET | /dashboard/member | MEMBER |

Staff refers to ADMIN and LIBRARIAN roles.

### Pagination and Search Example

```http
GET /api/v1/books?search=Java&page=0&size=5&sortBy=title&direction=asc
```

Protected endpoints require:

```http
Authorization: Bearer <access-token>
```

The complete endpoint reference is available in
[REST API Documentation](docs/API_DOCUMENTATION.md).

## Security Design

- Passwords are stored using BCrypt hashing.
- JWTs are signed using HS256.
- JWT signatures, expiration and issuer are validated.
- Protected requests are checked against account status.
- Role-based permissions are enforced on the backend.
- Production secrets are supplied through environment variables.
- Browser access is controlled through configurable CORS origins.
- The production frontend and backend use HTTPS.

These measures demonstrate application security concepts.
They do not constitute a comprehensive security audit.

## Automated Testing

The backend uses JUnit, Mockito, MockMvc and
Spring Security testing support.

### Verified Regression Results

| Metric | Result |
|---|---:|
| Tests Executed | 168 |
| Tests Passed | 168 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven Execution Time | 23.307 seconds |

Workflow: LibTrack CI #5

Commit: `5956dbb`

Date: December 11, 2026

Backend build: SUCCESS

Frontend lint and production build: PASSED

These results represent the configured regression suite.
A 100 percent pass rate does not imply 100 percent
source-code coverage.

### Production Verification

| Scenario | Observed Result |
|---|---|
| Backend health check | 200 OK |
| Administrator login | Successful |
| Unauthenticated staff API request | 401 Unauthorized |
| Member accessing staff API | 403 Forbidden |
| Member retrieving personal loans | 200 OK |
| Book and inventory creation | Successful |
| Book issuing and returning | Successful |
| Personal borrowing history | Successful |
| Paginated catalog request | 200 OK |

### Continuous Integration

GitHub Actions performs backend and frontend checks.

The backend workflow uses Java 21, a temporary
PostgreSQL 18 test database and a generated JWT secret.

The frontend workflow uses Node.js 24 and executes
ESLint and the Vite production build.

Production database credentials are not required
by the CI regression workflow.

[View GitHub Actions](https://github.com/anudeep120803/LibTrack/actions)

## Repository Structure

```text
LibTrack/
├── .github/
│   └── workflows/
│       └── ci.yml
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
├── database/
│   └── constraints.sql
├── frontend/
│   ├── public/
│   ├── src/
│   ├── .env.example
│   ├── package.json
│   ├── vite.config.js
│   └── vercel.json
├── docs/
│   ├── screenshots/
│   ├── SRS.md
│   ├── ARCHITECTURE.md
│   ├── DATABASE_DESIGN.md
│   ├── API_DOCUMENTATION.md
│   ├── TESTING.md
│   └── DEPLOYMENT.md
└── README.md
```

## Local Development Setup

### Prerequisites

- Java 21 or a compatible newer JDK.
- PostgreSQL.
- Node.js 24 recommended to match CI.
- npm.
- Git.
- PowerShell 7 for the Windows examples below.

### 1. Clone the Repository

```bash
git clone https://github.com/anudeep120803/LibTrack.git
cd LibTrack
```

### 2. Create a Local Database

Execute in PostgreSQL:

```sql
CREATE DATABASE libtrack_db;
```

Default database configuration:

| Setting | Value |
|---|---|
| Host | localhost |
| Port | 5432 |
| Database | libtrack_db |
| Username | postgres |

### 3. Configure Backend Environment Variables

| Variable | Purpose |
|---|---|
| DB_PASSWORD | Default local database password |
| SPRING_DATASOURCE_URL | Optional JDBC URL override |
| SPRING_DATASOURCE_USERNAME | Optional username override |
| SPRING_DATASOURCE_PASSWORD | Optional password override |
| JWT_SECRET | Base64 signing secret |
| ADMIN_EMAIL | Initial administrator email |
| ADMIN_PASSWORD | Initial administrator password |
| APP_CORS_ALLOWED_ORIGINS | Allowed browser origins |

Example PowerShell configuration:

```powershell
$env:DB_PASSWORD = Read-Host "Database password" -MaskInput

$env:JWT_SECRET = [Convert]::ToBase64String(
    [System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32)
)

$env:ADMIN_EMAIL = "admin@example.com"

$env:ADMIN_PASSWORD = Read-Host "Admin password" -MaskInput
```

The JWT secret must contain at least 32 bytes
after Base64 decoding.

The administrator password must contain at least
12 characters and must not exceed 72 UTF-8 bytes.

The application initializes the first administrator
when valid credentials are provided and no
administrator already exists.

Changing initialization environment variables
does not overwrite existing administrator credentials.

Never commit actual passwords or signing secrets.

### 4. Run the Backend

From the repository root, in the same PowerShell
terminal containing the environment variables:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend health endpoint:

    http://localhost:8080/api/v1/health

### 5. Apply Database Constraints

After Hibernate creates the database tables,
execute `database/constraints.sql` against the
local libtrack_db database using a PostgreSQL client.

### 6. Configure and Run the Frontend

Open another terminal from the repository root:

```powershell
cd frontend
Copy-Item .env.example .env.local
npm ci
npm run dev
```

The frontend configuration uses:

```dotenv
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

Local application:

    http://localhost:5173

Frontend environment variables are included in
the generated client application and must never
contain private credentials.

### 7. Run Backend Tests

From the backend directory:

```powershell
.\mvnw.cmd clean test
```

Use a separate development or test database
and configure the required environment variables.

Do not run database-dependent regression tests
against production.

### 8. Run Frontend Quality Checks

From the frontend directory:

```bash
npm run lint
npm run build
```

## Cloud Deployment

```mermaid
flowchart TD
    G[GitHub Repository]
    CI[GitHub Actions]
    V[Vercel - React Frontend]
    R[Render - Spring Boot]
    N[(Neon PostgreSQL)]
    M[UptimeRobot]

    G --> CI
    G --> V
    G --> R
    V -->|HTTPS REST API| R
    R -->|JDBC SSL| N
    M -. HTTP Monitoring .-> V
    M -. Health Monitoring .-> R
```

| Component | Platform |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Database | Neon PostgreSQL |
| Continuous Integration | GitHub Actions |
| Availability Monitoring | UptimeRobot |

The Spring Boot backend uses a multi-stage
Docker build with Java 21 and a non-root
runtime user.

The frontend uses a configurable production API URL
and Vercel rewrites for React Router navigation.

UptimeRobot monitors frontend and backend HTTP
availability at five-minute intervals.

CI regression verification and platform deployment
are configured separately.

## Demonstration Dataset

The production database contained the following
records during verification on December 11, 2026.

| Record Type | Count |
|---|---:|
| Book Titles | 10 |
| Physical Copies | 20 |
| Available Copies | 17 |
| Authors | 5 |
| Categories | 8 |
| Total Users | 7 |
| Registered Members | 5 |
| Total Loans | 5 |
| Active Loans | 3 |
| Returned Loans | 2 |

These counts represent a demonstration snapshot
and may change during normal application usage.

## Project Documentation

| Document | Description |
|---|---|
| [Software Requirements Specification](docs/SRS.md) | Functional and non-functional requirements, business rules and acceptance criteria |
| [System Architecture](docs/ARCHITECTURE.md) | Application layers, authentication, request lifecycle and deployment architecture |
| [Database Design](docs/DATABASE_DESIGN.md) | Entity relationships, complete data dictionary, constraints and indexes |
| [REST API Documentation](docs/API_DOCUMENTATION.md) | Endpoint reference, permissions, parameters and selected examples |
| [Testing Documentation](docs/TESTING.md) | Regression results, testing strategy and production verification |
| [Deployment Documentation](docs/DEPLOYMENT.md) | Cloud hosting, Docker configuration, environment variables and troubleshooting |

## Engineering Concepts Demonstrated

- Object-oriented programming.
- REST API design.
- Layered application architecture.
- Dependency injection.
- DTO-based API design.
- Object-relational mapping.
- Relational database normalization.
- Role-based authorization.
- Stateless JWT authentication.
- BCrypt password hashing.
- Transaction management.
- Optimistic locking.
- Database-level integrity constraints.
- Server-side pagination and sorting.
- Centralized exception handling.
- SQL aggregation and reporting.
- Automated service and controller testing.
- Continuous integration.
- Cloud application deployment.

## Known Limitations and Future Enhancements

The current release is intended as a full-stack
portfolio application.

Potential future improvements include:

- Additional integration and concurrency stress testing.
- Automated database migration management.
- Automated overdue notifications.
- Book reservation queues.
- Additional security hardening.
- Advanced reporting and export functionality.
- Accessibility and browser compatibility verification.
- Expanded application observability.

Free-tier hosting does not guarantee uninterrupted
availability or enterprise-level performance.

## Project Status

The full-stack application has been implemented,
deployed and verified through selected production
workflows and automated regression testing.

LibTrack demonstrates practical Java full-stack
development, relational database design, secure
REST APIs, business logic, testing and deployment.

## Author

**Patlola Anudeep Reddy**

Java Full-Stack Developer

[GitHub Profile](https://github.com/anudeep120803)
