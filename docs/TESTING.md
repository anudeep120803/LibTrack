
# Testing and Quality Assurance

## LibTrack — Library Management System

| Document Information | Details |
|----------------------|---------|
| Project | LibTrack |
| Author | Patlola Anudeep Reddy |
| Version | 1.0 |
| Date | December 11, 2026 |

---

## 1. Testing Objectives

The testing strategy is designed to verify
application business rules, REST API behavior,
authentication, authorization and data integrity.

The project combines automated regression
testing with manual production verification.

## 2. Testing Technologies

| Technology | Purpose |
|------------|---------|
| JUnit | Automated Java testing |
| Mockito | Dependency mocking |
| MockMvc | Spring MVC request verification |
| Spring Security Test | Authentication and authorization testing |
| Postman | Manual REST API testing |
| ESLint | Frontend static code analysis |
| Vite | Frontend production build verification |
| GitHub Actions | Continuous integration |
| UptimeRobot | HTTP availability monitoring |

## 3. Backend Testing Strategy

### 3.1 Service Testing

Service tests verify business logic independently
of unnecessary external dependencies.

Covered areas include:

- Authentication and login.
- Administrator operations.
- Book catalog management.
- Book searching and updating.
- Inventory management.
- Book deletion protection.
- Borrowing and returning.
- Dashboard reporting.

### 3.2 Controller Testing

Controller tests verify REST API behavior.

Testing areas include:

- Request mapping.
- Request validation.
- HTTP response status codes.
- Controller-service interactions.
- Error responses.

### 3.3 Security Testing

Security tests verify selected authentication
and authorization behaviors.

Testing areas include:

- JWT-related security behavior.
- Protected endpoint access.
- Role-based permissions.
- Password encoding.
- Restricted book operations.
- Restricted loan operations.

### 3.4 Exception Handling

Exception handling tests verify applicable
application error responses and centralized
exception handling behavior.

## 4. Automated Regression Results

The GitHub Actions backend regression job
completed successfully on December 11, 2026.

Workflow: LibTrack CI #5

Commit: 5956dbb

| Metric | Result |
|--------|--------|
| Tests executed | 168 |
| Tests passed | 168 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven execution time | 23.307 seconds |
| Build status | BUILD SUCCESS |

The configured regression suite achieved
a 100 percent test pass rate for this run.

This does not imply 100 percent source-code
coverage or exhaustive application verification.

## 5. Frontend Quality Checks

The frontend uses ESLint for static analysis.

The local lint command completed without
reported errors.

The Vite production build completed successfully.

The GitHub Actions Frontend Lint and Build
job also passed.

## 6. Continuous Integration

GitHub Actions automates backend regression
testing and frontend lint and build checks.

Workflow configuration is maintained under:

    .github/workflows/

Five workflow runs were observed as successful
on December 11, 2026.

Workflow results:

https://github.com/anudeep120803/LibTrack/actions

## 7. Manual Production Verification

| Test ID | Scenario | Observed Result |
|---------|----------|-----------------|
| PT-01 | Backend health request | 200 OK |
| PT-02 | Administrator login | Successful |
| PT-03 | Unauthenticated staff access | 401 Unauthorized |
| PT-04 | Member accessing staff dashboard | 403 Forbidden |
| PT-05 | Member retrieving personal loans | 200 OK |
| PT-06 | Book creation | Successful |
| PT-07 | Author and category creation | Successful |
| PT-08 | Physical inventory creation | Successful |
| PT-09 | Book issuing | Successful |
| PT-10 | Book returning | Successful |
| PT-11 | Member borrowing history | Successful |
| PT-12 | Catalog alphabetical sorting | Successful |
| PT-13 | Paginated catalog request | 200 OK |
| PT-14 | Frontend lint | Successful |
| PT-15 | Frontend production build | Successful |

The selected production checks demonstrate
important end-to-end application workflows.

## 8. Authorization Verification

### 8.1 Missing Authentication

Request:

    GET /api/v1/dashboard/staff

Authorization: None.

Observed result:

    401 Unauthorized

### 8.2 Insufficient Permissions

Request:

    GET /api/v1/dashboard/staff

Authorization: Valid member JWT.

Observed result:

    403 Forbidden

### 8.3 Authorized Personal Data Access

Request:

    GET /api/v1/loans/me

Authorization: Valid member JWT.

Observed result:

    200 OK

The observed response contained the authenticated
demonstration member's borrowing record.

## 9. Inventory and Loan Verification

The following demonstration scenario was tested
using the deployed application.

| Metric | Before | After Issuing 5 | After Returning 2 |
|--------|--------|-----------------|-------------------|
| Physical copies | 10 | 10 | 10 |
| Available copies | 10 | 5 | 7 |
| Active loans | 0 | 5 | 3 |
| Returned loans | 0 | 0 | 2 |

The initial and final dashboard states were
verified from application screenshots.

The intermediate values represent the expected
state after five successful issue operations.

The catalog was subsequently expanded to
20 physical copies with 17 available copies
and 3 active loans.

## 10. Running Backend Tests

From the backend directory on Windows:

```powershell
.\mvnw.cmd clean test
```

Configure an appropriate isolated development
or test database and required environment
variables before running database-dependent tests.

Do not run destructive integration tests
against the production Neon database.

## 11. Running Frontend Checks

From the frontend directory:

```bash
npm ci
npm run lint
npm run build
```

## 12. Availability Monitoring

UptimeRobot monitors two public endpoints:

- LibTrack frontend.
- Spring Boot backend health endpoint.

Both monitors were observed in the Up state
with five-minute monitoring intervals.

HTTP monitoring does not verify every business
operation or establish uninterrupted availability.

## 13. Testing Limitations

The current testing results do not establish:

- Exhaustive source-code coverage.
- Comprehensive penetration testing.
- Full concurrency stress testing.
- Production load-testing guarantees.
- Complete browser compatibility coverage.
- Formal accessibility compliance.
- Guaranteed production availability.

These areas represent potential future
quality assurance improvements.

## 14. Conclusion

LibTrack combines automated backend regression
tests, frontend quality checks, manual API
verification and cloud availability monitoring.

The configured regression suite passed all
168 executed tests on December 11, 2026.

Selected production workflows were also
verified using the deployed application
and Postman.

---

Prepared by Patlola Anudeep Reddy.

Document version: 1.0
