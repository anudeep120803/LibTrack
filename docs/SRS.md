
# Software Requirements Specification (SRS)

## LibTrack — Library Management System

| Document Information | Details |
|----------------------|---------|
| Project Name | LibTrack |
| Document Version | 1.0 |
| Document Type | Software Requirements Specification |
| Author | Patlola Anudeep Reddy |
| Date | December 11, 2026 |
| Project Type | Java Full-Stack Web Application |
| Status | Implemented and deployed |

---

## 1. Introduction

### 1.1 Purpose

This document defines the functional requirements,
non-functional requirements, business rules, system
constraints and acceptance criteria for LibTrack.

LibTrack is a web-based library management application
designed to simplify library administration, catalog
management, physical inventory tracking and book
circulation.

The application provides separate workspaces for
administrators, librarians and library members.

### 1.2 Project Scope

The system supports:

- User registration and authentication.
- Role-based authorization.
- Administrator and librarian operations.
- Book catalog management.
- Author and category management.
- Physical book inventory tracking.
- Book issuing and returning.
- Member-specific borrowing history.
- Overdue loan detection.
- Library dashboard reporting.
- Cloud deployment and availability monitoring.

The system is intended for educational institutions
and small to medium-sized libraries and serves as a
demonstration of practical full-stack development.

### 1.3 Intended Audience

- Software developers.
- Project evaluators.
- Technical recruiters.
- Library administrators.
- Librarians.
- Library members.
- Future application maintainers.

### 1.4 Definitions and Abbreviations

| Term | Definition |
|------|------------|
| SRS | Software Requirements Specification |
| API | Application Programming Interface |
| REST | Representational State Transfer |
| JWT | JSON Web Token |
| RBAC | Role-Based Access Control |
| ISBN | International Standard Book Number |
| CRUD | Create, Read, Update and Delete |
| JPA | Jakarta Persistence API |
| DTO | Data Transfer Object |
| CORS | Cross-Origin Resource Sharing |
| CI | Continuous Integration |
| Book Title | A catalog record representing a book |
| Physical Copy | An individually identifiable copy of a book |
| Loan | A record of a book borrowing transaction |
| Staff | An administrator or librarian |

---

## 2. Overall System Description

### 2.1 Product Perspective

LibTrack is a standalone full-stack web application
consisting of three primary components:

1. A React frontend for user interaction.
2. A Spring Boot backend for business logic and security.
3. A PostgreSQL database for persistent storage.

The frontend communicates with the backend through
REST APIs using JSON.

Authentication is implemented using signed JWTs,
while authorization is enforced by Spring Security.

### 2.2 System Objectives

- Reduce manual library record management.
- Maintain accurate book availability.
- Prevent inconsistent borrowing records.
- Protect administrative operations.
- Provide members with personal borrowing information.
- Support searchable and paginated book catalogs.
- Maintain persistent and consistent library data.
- Provide operational statistics to library staff.

### 2.3 User Classes

#### Administrator

The administrator manages users, creates librarians,
controls account status and performs library
management operations.

#### Librarian

The librarian manages books, authors, categories,
physical inventory and book circulation.

Librarians cannot perform administrator-only
user-management operations.

#### Member

A member can browse the catalog, check availability
and view personal borrowing records and due dates.

Members cannot directly modify library inventory
or perform staff-only operations.

#### Public API Consumer

An unauthenticated visitor can access permitted
public endpoints such as catalog retrieval,
registration, login and the health endpoint.

Protected operations require authentication
and appropriate permissions.

### 2.4 Operating Environment

| Component | Environment |
|-----------|-------------|
| Frontend | React, JavaScript, Vite, Tailwind CSS |
| Backend | Java 21, Spring Boot 4.2.0 |
| Database | PostgreSQL |
| Security | Spring Security, JWT, BCrypt |
| Frontend Hosting | Vercel |
| Backend Hosting | Render |
| Database Hosting | Neon |
| Monitoring | UptimeRobot |
| Version Control | Git and GitHub |
| Automated Testing | JUnit, Mockito, MockMvc |
| Continuous Integration | GitHub Actions |

---

## 3. Functional Requirements

### 3.1 Authentication and Authorization

| ID | Requirement |
|----|-------------|
| FR-AUTH-01 | The system shall allow users to register as members. |
| FR-AUTH-02 | The system shall validate registration information. |
| FR-AUTH-03 | The system shall prevent duplicate email registrations. |
| FR-AUTH-04 | The system shall authenticate users using valid email and password credentials. |
| FR-AUTH-05 | The system shall store passwords using BCrypt hashing. |
| FR-AUTH-06 | The system shall issue a signed JWT after successful authentication. |
| FR-AUTH-07 | The system shall validate JWT signatures and expiration. |
| FR-AUTH-08 | The system shall enforce ADMIN, LIBRARIAN and MEMBER permissions. |
| FR-AUTH-09 | The system shall prevent disabled accounts from accessing protected resources. |
| FR-AUTH-10 | The frontend shall support user sign-out. |

### 3.2 User Administration

| ID | Requirement |
|----|-------------|
| FR-USER-01 | Administrators shall be able to view registered users. |
| FR-USER-02 | Administrators shall be able to create librarian accounts. |
| FR-USER-03 | Administrators shall be able to enable or disable permitted user accounts. |
| FR-USER-04 | The system shall protect administrator accounts according to administrative business rules. |
| FR-USER-05 | User management shall support searching, filtering, sorting and pagination. |
| FR-USER-06 | Staff shall be able to look up members for borrowing operations. |
| FR-USER-07 | Members and librarians shall not access administrator-only user-management endpoints. |

### 3.3 Book Catalog Management

| ID | Requirement |
|----|-------------|
| FR-BOOK-01 | Staff shall be able to create book records. |
| FR-BOOK-02 | Staff shall be able to update book records. |
| FR-BOOK-03 | Staff shall be able to delete eligible book records. |
| FR-BOOK-04 | The system shall validate book information. |
| FR-BOOK-05 | The system shall prevent duplicate ISBN records. |
| FR-BOOK-06 | Users shall be able to retrieve book information. |
| FR-BOOK-07 | The catalog shall support searching by title or ISBN. |
| FR-BOOK-08 | The catalog shall support server-side pagination. |
| FR-BOOK-09 | The catalog shall support sorting using permitted fields. |
| FR-BOOK-10 | Users shall be able to check book availability. |
| FR-BOOK-11 | The system shall protect records whose deletion would violate database integrity. |

### 3.4 Authors and Categories

| ID | Requirement |
|----|-------------|
| FR-CAT-01 | Staff shall be able to manage author records. |
| FR-CAT-02 | Staff shall be able to manage category records. |
| FR-CAT-03 | A book shall support associations with multiple authors. |
| FR-CAT-04 | An author shall support associations with multiple books. |
| FR-CAT-05 | A book shall support associations with multiple categories. |
| FR-CAT-06 | A category shall support associations with multiple books. |
| FR-CAT-07 | The system shall prevent category names that differ only by case. |

### 3.5 Physical Inventory Management

| ID | Requirement |
|----|-------------|
| FR-INV-01 | The system shall maintain separate book-title and physical-copy records. |
| FR-INV-02 | Staff shall be able to create physical book copies. |
| FR-INV-03 | Each physical book copy shall have a unique identification code. |
| FR-INV-04 | Each physical copy shall reference a valid book record. |
| FR-INV-05 | The system shall track physical-copy availability. |
| FR-INV-06 | The inventory model shall support AVAILABLE, BORROWED, MAINTENANCE and LOST states. |
| FR-INV-07 | The system shall protect inventory relationships using database constraints. |
| FR-INV-08 | The system shall support optimistic locking for applicable inventory updates. |

### 3.6 Book Borrowing

| ID | Requirement |
|----|-------------|
| FR-LOAN-01 | Administrators and librarians shall be able to issue books. |
| FR-LOAN-02 | Books shall be issued only to eligible, enabled members. |
| FR-LOAN-03 | A physical copy shall be available before it can be issued. |
| FR-LOAN-04 | The system shall create a loan record when a book is issued. |
| FR-LOAN-05 | The system shall calculate a default borrowing period of 14 days. |
| FR-LOAN-06 | An issued copy shall be marked as BORROWED. |
| FR-LOAN-07 | A physical copy shall not have multiple active loans simultaneously. |
| FR-LOAN-08 | Borrowing operations shall execute transactionally. |
| FR-LOAN-09 | Staff shall be able to retrieve loan records. |
| FR-LOAN-10 | Members shall be able to retrieve only their personal loan records through the member loan endpoint. |

### 3.7 Book Returning

| ID | Requirement |
|----|-------------|
| FR-RET-01 | Staff shall be able to process book returns. |
| FR-RET-02 | The system shall record the return date and time. |
| FR-RET-03 | A successfully returned loan shall be marked as returned. |
| FR-RET-04 | A successfully returned physical copy shall become available. |
| FR-RET-05 | Historical borrowing records shall remain available after return. |
| FR-RET-06 | Return operations shall execute transactionally. |
| FR-RET-07 | The system shall reject invalid return operations. |

### 3.8 Dashboard Reporting

| ID | Requirement |
|----|-------------|
| FR-DASH-01 | Staff shall be able to view library-wide statistics. |
| FR-DASH-02 | The staff dashboard shall display book and physical-copy counts. |
| FR-DASH-03 | The staff dashboard shall display inventory availability. |
| FR-DASH-04 | The staff dashboard shall display member statistics. |
| FR-DASH-05 | The staff dashboard shall display active, returned and overdue loan statistics. |
| FR-DASH-06 | Members shall be able to view personal borrowing statistics. |
| FR-DASH-07 | Members shall be able to view recent personal borrowing history. |
| FR-DASH-08 | The system shall calculate overdue loan information based on applicable due dates. |
| FR-DASH-09 | Dashboard statistics shall be retrieved from persistent application data. |

### 3.9 Frontend Requirements

| ID | Requirement |
|----|-------------|
| FR-UI-01 | The frontend shall provide login and registration interfaces. |
| FR-UI-02 | The frontend shall provide role-specific workspaces. |
| FR-UI-03 | The frontend shall display navigation appropriate to the authenticated role. |
| FR-UI-04 | Staff shall be provided with catalog, inventory and loan-management interfaces. |
| FR-UI-05 | Members shall be provided with catalog and personal-loan interfaces. |
| FR-UI-06 | The frontend shall communicate with backend REST APIs. |
| FR-UI-07 | The frontend shall display meaningful validation and API errors. |
| FR-UI-08 | The frontend shall handle invalid or expired authentication. |
| FR-UI-09 | The frontend shall support navigation using React Router. |

---

## 4. Role-Based Access Control

| Operation | ADMIN | LIBRARIAN | MEMBER |
|-----------|:-----:|:---------:|:------:|
| Browse books | Yes | Yes | Yes |
| Check availability | Yes | Yes | Yes |
| Manage books | Yes | Yes | No |
| Manage authors | Yes | Yes | No |
| Manage categories | Yes | Yes | No |
| Manage book relationships | Yes | Yes | No |
| Manage physical inventory | Yes | Yes | No |
| Issue books | Yes | Yes | No |
| Return books | Yes | Yes | No |
| View all loans | Yes | Yes | No |
| Staff dashboard | Yes | Yes | No |
| Manage users | Yes | No | No |
| Create librarians | Yes | No | No |
| Personal loan history | No | No | Yes |
| Member dashboard | No | No | Yes |

Backend authorization shall be the authoritative
security boundary.

Hiding frontend navigation alone shall not be
considered sufficient access control.

---

## 5. Non-Functional Requirements

### 5.1 Security

| ID | Requirement |
|----|-------------|
| NFR-SEC-01 | Passwords shall not be stored in plaintext. |
| NFR-SEC-02 | Protected requests shall require valid authentication. |
| NFR-SEC-03 | Protected operations shall enforce role permissions. |
| NFR-SEC-04 | JWT signing secrets shall be stored outside source code. |
| NFR-SEC-05 | Production database credentials shall be supplied through environment configuration. |
| NFR-SEC-06 | Production browser communication shall use HTTPS. |
| NFR-SEC-07 | Allowed browser origins shall be configurable through CORS. |
| NFR-SEC-08 | Authentication errors shall use appropriate HTTP status codes. |
| NFR-SEC-09 | Passwords, access tokens and signing secrets shall not be published in documentation. |

### 5.2 Performance

| ID | Requirement |
|----|-------------|
| NFR-PERF-01 | Large catalog result sets shall support pagination. |
| NFR-PERF-02 | Sorting shall be restricted to supported fields. |
| NFR-PERF-03 | Database queries shall avoid unnecessary data retrieval where practical. |
| NFR-PERF-04 | Dashboard statistics shall use appropriate aggregation queries. |
| NFR-PERF-05 | The frontend shall accommodate expected cloud-hosting startup delays. |

No fixed response-time service-level agreement is
claimed for the current free-tier deployment.

### 5.3 Reliability and Data Integrity

| ID | Requirement |
|----|-------------|
| NFR-REL-01 | Borrowing and returning shall use database transactions. |
| NFR-REL-02 | Required relationships shall be protected using foreign keys. |
| NFR-REL-03 | Uniqueness rules shall be enforced where required. |
| NFR-REL-04 | Optimistic locking shall protect applicable concurrent inventory modifications. |
| NFR-REL-05 | Historical loan records shall be preserved after normal return operations. |
| NFR-REL-06 | Invalid requests shall not intentionally produce inconsistent inventory states. |

### 5.4 Maintainability

| ID | Requirement |
|----|-------------|
| NFR-MAINT-01 | The backend shall follow a layered architecture. |
| NFR-MAINT-02 | Controllers, services and persistence responsibilities shall be separated. |
| NFR-MAINT-03 | API request and response models shall use DTOs where appropriate. |
| NFR-MAINT-04 | Exception handling shall be centralized where practical. |
| NFR-MAINT-05 | Source code shall be maintained using Git. |
| NFR-MAINT-06 | Automated regression checks shall be maintained through GitHub Actions. |
| NFR-MAINT-07 | Project setup and system behavior shall be documented. |

### 5.5 Usability

| ID | Requirement |
|----|-------------|
| NFR-USE-01 | The application shall provide clear role-specific navigation. |
| NFR-USE-02 | Forms shall provide meaningful input labels. |
| NFR-USE-03 | The application shall communicate loading, success and error states where applicable. |
| NFR-USE-04 | Library statistics shall be presented in understandable dashboard layouts. |
| NFR-USE-05 | The frontend shall maintain consistent visual styling. |

### 5.6 Availability

| ID | Requirement |
|----|-------------|
| NFR-AVL-01 | The deployed application shall be accessible through public HTTPS URLs. |
| NFR-AVL-02 | The backend shall provide a public health endpoint. |
| NFR-AVL-03 | Frontend and backend HTTP availability shall be monitored. |
| NFR-AVL-04 | Monitoring shall operate independently of the developer's local computer. |

The application uses free-tier cloud infrastructure.
Continuous availability and uninterrupted service
are not guaranteed.

---

## 6. Business Rules

| ID | Business Rule |
|----|---------------|
| BR-01 | Public registration creates member accounts. |
| BR-02 | Only administrators can create librarian accounts. |
| BR-03 | Administrator initialization requires valid environment-provided credentials when no administrator exists. |
| BR-04 | An existing initial administrator shall not be overwritten automatically. |
| BR-05 | Disabled members shall not receive new loans. |
| BR-06 | Each book record shall have a unique ISBN. |
| BR-07 | Each physical copy shall have a unique copy code. |
| BR-08 | Only available physical copies can be issued. |
| BR-09 | A physical copy can have only one active loan at a time. |
| BR-10 | The standard borrowing period is 14 days. |
| BR-11 | Returning a book shall restore its availability. |
| BR-12 | Returning a book shall preserve the historical loan record. |
| BR-13 | Members shall access only their own personal borrowing records. |
| BR-14 | Category names shall be unique without regard to case. |
| BR-15 | Operations violating required record relationships shall be rejected. |

---

## 7. Data Requirements

### 7.1 Database Entities

| Entity | Description |
|--------|-------------|
| users | User accounts, password hashes and account status |
| roles | Application role definitions |
| user_roles | User-to-role relationships |
| books | Book titles, ISBNs and descriptions |
| authors | Author names and biographies |
| categories | Category information |
| book_authors | Book-to-author associations |
| book_categories | Book-to-category associations |
| book_copies | Physical inventory records |
| loans | Borrowing and returning transactions |

### 7.2 Data Relationships

- Users and roles have a many-to-many relationship.
- Books and authors have a many-to-many relationship.
- Books and categories have a many-to-many relationship.
- A book can have multiple physical copies.
- A member can have multiple historical loans.
- A physical copy can have multiple historical loans.
- A physical copy can have at most one active loan.

### 7.3 Data Integrity

The system uses:

- Primary keys.
- Foreign keys.
- Unique identifiers.
- Application-level validation.
- Transaction management.
- Optimistic locking.
- Case-insensitive category uniqueness.
- Partial unique indexing for active loans.

Additional PostgreSQL indexes are defined in:

    database/constraints.sql

The deployment procedure must ensure that these
indexes exist with the intended definitions.

---

## 8. External Interface Requirements

### 8.1 User Interface

The application provides:

- Login page.
- Member registration page.
- Administrator workspace.
- Librarian workspace.
- Member workspace.
- Book catalog.
- Author and category pages.
- Book relationship management.
- Physical inventory management.
- Loan management.
- User administration.
- Personal borrowing history.

### 8.2 Software Interfaces

The React frontend communicates with the
Spring Boot backend using HTTP-based REST APIs.

JSON is used for application request and response
payloads where applicable.

Protected API requests use an Authorization header:

    Authorization: Bearer <access-token>

### 8.3 Database Interface

Spring Data JPA and Hibernate manage entity-based
database persistence.

JdbcTemplate supports SQL-based queries and
dashboard aggregation.

The backend communicates with PostgreSQL using JDBC.

Production database connectivity requires secure
connection configuration.

---

## 9. Key Use Cases

### UC-01: Member Registration

**Actor:** Public user.

**Preconditions:** The supplied email is not already registered.

**Main flow:**

1. The user opens the registration page.
2. The user enters the required information.
3. The system validates the information.
4. The system hashes the password.
5. The system creates a member account.

**Postcondition:** A member account exists in the database.

**Alternative flow:** Invalid or duplicate information is rejected.

### UC-02: User Login

**Actor:** Administrator, librarian or member.

**Preconditions:** A valid, enabled account exists.

**Main flow:**

1. The user enters email and password.
2. The backend validates the credentials.
3. The backend generates a signed JWT.
4. The frontend receives authentication information.
5. The user enters the appropriate workspace.

**Postcondition:** The user can access authorized resources.

**Alternative flow:** Invalid credentials or disabled accounts
are rejected.

### UC-03: Create a Book

**Actor:** Administrator or librarian.

**Preconditions:** The staff user is authenticated and authorized.

**Main flow:**

1. Staff opens the book management page.
2. Staff enters the title, ISBN and description.
3. The system validates the request.
4. The system checks ISBN uniqueness.
5. The system saves the book record.

**Postcondition:** A new catalog record exists.

**Alternative flow:** Invalid information or duplicate ISBN
records are rejected.

### UC-04: Add Physical Inventory

**Actor:** Administrator or librarian.

**Preconditions:** The corresponding book record exists.

**Main flow:**

1. Staff selects a book.
2. Staff enters a unique physical-copy code.
3. The system validates the request.
4. The system creates the inventory record.
5. Availability statistics reflect the new copy.

**Postcondition:** A physical book copy exists.

### UC-05: Issue a Book

**Actor:** Administrator or librarian.

**Preconditions:**

- The staff account is authorized.
- The member exists and is enabled.
- The selected physical copy is available.

**Main flow:**

1. Staff selects a member.
2. Staff selects a physical book copy.
3. The backend validates eligibility and availability.
4. The backend calculates the due date.
5. The backend creates a loan record.
6. The physical copy becomes borrowed.
7. The transaction is committed.

**Postcondition:** An active loan exists and inventory
availability is updated.

**Alternative flow:** Unavailable copies or ineligible
members are rejected.

### UC-06: Return a Book

**Actor:** Administrator or librarian.

**Preconditions:** An eligible active loan exists.

**Main flow:**

1. Staff opens the loan management page.
2. Staff selects the active loan.
3. Staff initiates the return operation.
4. The backend validates the operation.
5. The return timestamp is recorded.
6. The loan is marked as returned.
7. The physical copy becomes available.

**Postcondition:** The historical loan is preserved and
the physical copy is available again.

### UC-07: View Personal Borrowing History

**Actor:** Member.

**Preconditions:** The member is authenticated.

**Main flow:**

1. The member opens the personal workspace.
2. The frontend requests personal loan information.
3. The backend identifies the authenticated member.
4. The backend retrieves that member's records.
5. The frontend displays loan status and due dates.

**Postcondition:** The member sees personal borrowing records.

---

## 10. Constraints and Assumptions

### 10.1 Constraints

- The application requires a supported Java runtime.
- PostgreSQL is the relational database platform.
- The frontend requires a modern web browser.
- Cloud access requires an internet connection.
- Free-tier hosting imposes resource and availability limits.
- The project currently uses a fixed default borrowing period.
- Production credentials must remain private.

### 10.2 Assumptions

- Administrators manage librarian account creation.
- Staff members maintain accurate physical inventory records.
- Library members provide valid registration information.
- Staff process physical borrowing and return transactions.
- The database schema and required custom indexes are configured.
- Users follow the intended library operational workflow.

### 10.3 Out of Scope

The current release does not claim support for:

- Online fine payments.
- Automated email or SMS reminders.
- Barcode scanner hardware integration.
- Book reservation queues.
- Multi-branch library administration.
- Inter-library lending.
- Native mobile applications.
- Enterprise single sign-on.
- Dedicated disaster-recovery infrastructure.

These may be considered future enhancements.

---

## 11. Acceptance Criteria

| ID | Acceptance Criterion |
|----|----------------------|
| AC-01 | Valid credentials shall allow successful login. |
| AC-02 | Unauthenticated requests to protected staff APIs shall return HTTP 401. |
| AC-03 | A member requesting a staff-only API shall receive HTTP 403. |
| AC-04 | An authenticated member shall receive personal loan records successfully. |
| AC-05 | Staff shall be able to create and retrieve book records. |
| AC-06 | Newly created physical copies shall appear in inventory statistics. |
| AC-07 | Issuing a book shall reduce available inventory and increase active loans. |
| AC-08 | Returning a book shall restore inventory availability. |
| AC-09 | Returned loans shall remain visible in borrowing history. |
| AC-10 | Catalog pagination shall return the requested subset of records. |
| AC-11 | The frontend shall build successfully. |
| AC-12 | Configured automated regression tests shall complete successfully. |
| AC-13 | The deployed frontend and backend shall respond to HTTP requests. |
| AC-14 | Role-specific workspaces shall display appropriate navigation. |
| AC-15 | Required custom database indexes shall exist with the intended definitions. |

---

## 12. Verification Summary

### 12.1 Automated Testing

The GitHub Actions backend regression suite
completed successfully on December 11, 2026.

| Metric | Result |
|--------|--------|
| Tests executed | 168 |
| Tests passed | 168 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven execution time | 23.307 seconds |
| Build status | BUILD SUCCESS |

The frontend lint and build workflow also passed.

These results represent the configured regression
suite and do not establish exhaustive test coverage.

### 12.2 Production Verification

| Scenario | Observed Result |
|----------|-----------------|
| Backend health check | 200 OK |
| Administrator authentication | 200 OK |
| Unauthenticated staff access | 401 Unauthorized |
| Member access to staff API | 403 Forbidden |
| Member personal loan retrieval | 200 OK |
| Book catalog creation | Successful |
| Physical inventory creation | Successful |
| Book issuing | Successful |
| Book returning | Successful |
| Member borrowing history | Successful |
| Catalog pagination request | 200 OK |
| Frontend production build | Successful |
| Frontend lint | Successful |
| Frontend and backend monitoring | Operational at verification time |

### 12.3 Demonstration Dataset

The production demonstration database contained
the following records on December 11, 2026.

| Record Type | Count |
|-------------|-------|
| Book titles | 10 |
| Physical copies | 20 |
| Authors | 5 |
| Categories | 8 |
| Total users | 7 |
| Registered members | 5 |
| Total loans | 5 |
| Active loans | 3 |
| Returned loans | 2 |
| Available copies | 17 |

These values are a verification snapshot and may
change during normal application usage.

---

## 13. Deployment Information

| Component | Platform |
|-----------|----------|
| Frontend | Vercel |
| Backend | Render |
| Database | Neon PostgreSQL |
| Monitoring | UptimeRobot |
| Source Control | GitHub |

### Live Application

https://libtrack-nu.vercel.app

### Backend Health Endpoint

https://libtrack-backend-f50n.onrender.com/api/v1/health

### Source Repository

https://github.com/anudeep120803/LibTrack

---

## 14. Future Enhancements

Potential future improvements include:

- Broader integration and concurrency testing.
- Automated overdue notifications.
- Book reservation functionality.
- Fine calculation and payment integration.
- Advanced reporting and export functionality.
- Additional security hardening.
- Improved accessibility verification.
- Automated database schema migration management.
- Expanded application and database monitoring.

---

## 15. Conclusion

LibTrack demonstrates the implementation of a
full-stack library management system using Java,
Spring Boot, React and PostgreSQL.

The application combines role-based security,
relational database design, inventory management,
transactional business operations, automated testing
and cloud deployment.

This document establishes the functional and
non-functional requirements of the current release
and provides a reference for future maintenance,
evaluation and enhancement.

---

**Prepared by:** Patlola Anudeep Reddy

**Document Version:** 1.0
