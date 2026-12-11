
# Deployment Documentation

## LibTrack — Library Management System

| Document Information | Details |
|---|---|
| Author | Patlola Anudeep Reddy |
| Version | 1.0 |
| Date | December 11, 2026 |
| Deployment Type | Cloud-hosted full-stack application |

## 1. Deployment Overview

LibTrack is deployed using separate frontend,
backend and relational database hosting services.

| Component | Platform |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Database | Neon |
| Source Control | GitHub |
| Continuous Integration | GitHub Actions |
| Availability Monitoring | UptimeRobot |

Live application:

https://libtrack-nu.vercel.app

Backend health endpoint:

https://libtrack-backend-f50n.onrender.com/api/v1/health

Source repository:

https://github.com/anudeep120803/LibTrack

## 2. Deployment Architecture

```mermaid
flowchart TD
    G[GitHub Repository]
    CI[GitHub Actions]
    V[Vercel Frontend]
    R[Render Spring Boot Backend]
    N[(Neon PostgreSQL)]
    U[UptimeRobot]
    B[User Browser]

    G --> CI
    G --> V
    G --> R

    B --> V
    B -->|HTTPS REST API| R
    R -->|JDBC SSL| N

    U -. HTTP monitoring .-> V
    U -. Health monitoring .-> R
```

CI and platform deployments are configured
separately.

The workflow performs regression verification
rather than directly deploying the hosting services.

## 3. Production Database

| Setting | Configuration |
|---|---|
| Provider | Neon |
| Region | Singapore |
| Branch | production |
| Database | neondb |
| Schema | public |

Database setup:

1. Create a Neon PostgreSQL project.
2. Retrieve the database connection information.
3. Configure the Spring Boot JDBC connection.
4. Start the backend to initialize the schema.
5. Execute database/constraints.sql.
6. Verify the custom indexes.

Production database verification confirmed ten
tables, 37 columns and 17 indexes.

Both custom uniqueness indexes were present
with the intended definitions.

## 4. Backend Containerization

Docker configuration is located at:

    backend/Dockerfile

The application uses a multi-stage Docker build.

### Stage 1: Build

Base image:

    eclipse-temurin:21-jdk

Build process:

- Copy Maven Wrapper and pom.xml.
- Normalize Windows line endings in mvnw.
- Make the Maven Wrapper executable.
- Download Maven dependencies.
- Copy application source files.
- Package the executable Spring Boot JAR.

Build command:

    ./mvnw clean package -DskipTests -B

Tests are executed separately by GitHub Actions.

### Stage 2: Runtime

Base image:

    eclipse-temurin:21-jre

The executable JAR is copied from the build
stage into the runtime image.

The runtime container uses a non-root system
user named libtrack.

Container port:

    8080

Startup command:

    java -jar app.jar

The separation of build and runtime stages
avoids including the full build toolchain
in the final runtime image.

## 5. Render Backend Deployment

| Setting | Configuration |
|---|---|
| Service | libtrack-backend |
| Branch | main |
| Runtime | Docker |
| Region | Singapore |
| Root Directory | backend |
| Dockerfile | Dockerfile relative to root directory |
| Build Context | Root directory |
| Application Port | 8080 |
| Health Check Path | /api/v1/health |

The service was deployed using the free compute tier.

Deployment steps:

1. Create a Render Web Service.
2. Connect the LibTrack GitHub repository.
3. Select the main branch.
4. Set backend as the root directory.
5. Configure Docker as the runtime.
6. Configure environment variables.
7. Configure the health endpoint.
8. Deploy the service.
9. Inspect the application startup logs.
10. Verify the public health URL.

## 6. Backend Environment Variables

| Variable | Purpose |
|---|---|
| SPRING_DATASOURCE_URL | PostgreSQL JDBC URL |
| SPRING_DATASOURCE_USERNAME | Database username |
| SPRING_DATASOURCE_PASSWORD | Database password |
| JWT_SECRET | Base64 JWT signing secret |
| ADMIN_EMAIL | Initial administrator email |
| ADMIN_PASSWORD | Initial administrator password |
| APP_CORS_ALLOWED_ORIGINS | Allowed frontend origins |
| SERVER_PORT | Spring Boot application port |
| PORT | Hosting service port configuration |
| SPRING_JPA_SHOW_SQL | Hibernate SQL logging configuration |

Example JDBC structure:

    jdbc:postgresql://<database-host>/neondb?sslmode=require

The database username and password are supplied
separately through environment variables.

The JWT signing secret must be valid Base64
and contain at least 32 decoded bytes.

Initial administrator credentials are used only
when the application initializes an administrator
and no administrator already exists.

Changing those variables does not automatically
change an existing administrator's password.

Actual production credentials are intentionally
excluded from this document.

## 7. Frontend Deployment

The React frontend is deployed using Vercel.

| Setting | Configuration |
|---|---|
| Repository | LibTrack |
| Branch | main |
| Root Directory | frontend |
| Framework | Vite |
| Build Command | npm run build |
| Build Output | dist |

The frontend requires:

    VITE_API_BASE_URL

Production value:

    https://libtrack-backend-f50n.onrender.com/api/v1

Frontend environment variables are included in the
generated client application and must not contain
private credentials or signing secrets.

## 8. React Router Support

Configuration file:

    frontend/vercel.json

```json
{
  "$schema": "https://openapi.vercel.sh/vercel.json",
  "rewrites": [
    {
      "source": "/(.*)",
      "destination": "/index.html"
    }
  ]
}
```

The rewrite configuration supports client-side
navigation when accessing application routes
directly or refreshing the browser.

## 9. Production CORS

The React frontend and Spring Boot backend
are hosted on different origins.

The backend reads allowed origins using:

    APP_CORS_ALLOWED_ORIGINS

The deployed frontend origin must be included:

    https://libtrack-nu.vercel.app

CORS controls permitted cross-origin browser
requests.

It does not replace JWT authentication or
role-based authorization.

## 10. Continuous Integration

Workflow file:

    .github/workflows/ci.yml

Workflow name:

    LibTrack CI

Triggers:

- Pushes to main.
- Pull requests targeting main.
- Manual workflow dispatch.

Workflow permissions:

    contents: read

### Backend Job

| Setting | Configuration |
|---|---|
| Runner | ubuntu-latest |
| Java | Temurin 21 |
| Database Service | postgres:18 |
| Test Database | libtrack_test_db |
| Working Directory | backend |
| Timeout | 15 minutes |

The workflow starts a temporary PostgreSQL
service and uses an isolated test database.

A temporary Base64 JWT secret is generated
using OpenSSL.

The backend regression command is:

    ./mvnw --batch-mode clean test

The test database credentials are CI-only values,
not production database credentials.

### Frontend Job

| Setting | Configuration |
|---|---|
| Runner | ubuntu-latest |
| Node.js | 24 |
| Working Directory | frontend |
| Timeout | 10 minutes |

Commands:

    npm ci
    npm run lint
    npm run build

The frontend job validates code quality and
production build generation.

## 11. Verified CI Results

Recorded on December 11, 2026.

| Metric | Result |
|---|---|
| Workflow | LibTrack CI #5 |
| Commit | 5956dbb |
| Backend tests | 168 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Backend build | SUCCESS |
| Frontend lint | Passed |
| Frontend build | Passed |

These results apply to the recorded regression run.

## 12. Availability Monitoring

UptimeRobot monitors:

1. https://libtrack-nu.vercel.app
2. https://libtrack-backend-f50n.onrender.com/api/v1/health

Configured monitoring interval:

    5 minutes

Both monitors were observed as operational
during production verification.

Monitoring operates independently of the
developer's local computer.

Monitoring is used to detect HTTP availability
issues. It does not establish an availability
guarantee or comprehensive application health.

## 13. Deployment Troubleshooting

| Problem | Investigation |
|---|---|
| Database authentication failure | Verify current Neon credentials in Render |
| Hibernate JDBC metadata failure | Inspect underlying database connection errors |
| JWT initialization error | Check Base64 encoding and decoded secret length |
| Browser CORS error | Verify allowed frontend origins |
| Frontend cannot connect | Verify VITE_API_BASE_URL |
| Direct frontend route returns 404 | Verify Vercel rewrite configuration |
| Protected endpoint returns 401 | Verify authentication token |
| Protected endpoint returns 403 | Verify role permissions |
| Slow initial API response | Inspect hosting cold-start behavior |
| Failed CI workflow | Inspect backend or frontend job logs |

## 14. Security Considerations

- Keep production secrets outside source control.
- Never publish administrator credentials.
- Never expose the JWT signing secret to the frontend.
- Rotate any exposed database credentials.
- Review Git history before making a repository public.
- Use an isolated database for regression testing.
- Use HTTPS for production browser communication.
- Configure intended CORS origins.
- Apply and verify custom database indexes.
- Review application logs without exposing credentials.

## 15. Hosting Limitations

The current deployment uses free-tier services.

Potential limitations include:

- Backend cold-start delays.
- Limited compute and memory resources.
- Provider-specific usage limits.
- No guaranteed uninterrupted availability.
- Limited production observability.

The deployment is suitable as a portfolio
demonstration of full-stack development.

It does not claim enterprise-grade availability,
disaster recovery or comprehensive security auditing.

## 16. Related Documentation

- [Project README](../README.md)
- [Software Requirements Specification](SRS.md)
- [System Architecture](ARCHITECTURE.md)
- [Database Design](DATABASE_DESIGN.md)
- [REST API Documentation](API_DOCUMENTATION.md)
- [Testing Documentation](TESTING.md)

---

Prepared by Patlola Anudeep Reddy.

Document version: 1.0
