
# REST API Documentation

## LibTrack — Library Management System

| Document Information | Details |
|---|---|
| Author | Patlola Anudeep Reddy |
| Version | 1.0 |
| Date | December 11, 2026 |
| API Version | v1 |
| Data Format | JSON |

## 1. Base URLs

Production:

    https://libtrack-backend-f50n.onrender.com/api/v1

Local development:

    http://localhost:8080/api/v1

All routes below are relative to these base URLs.

## 2. Authentication and Authorization

Protected endpoints require a valid JWT.

    Authorization: Bearer <access-token>

JSON request bodies use:

    Content-Type: application/json

| Access Level | Description |
|---|---|
| Public | Authentication not required |
| ADMIN | Administrator role |
| Staff | ADMIN or LIBRARIAN role |
| MEMBER | Library member role |

The backend enforces permissions through
Spring Security.

## 3. Complete Endpoint Reference

The application contains eleven REST controllers
and 36 distinct HTTP method and path combinations.

The book collection endpoint has two GET mappings,
resulting in 37 mapping declarations.

### HealthController

| Method | Endpoint | Access |
|---|---|---|
| GET | /health | Public |

### AuthController

| Method | Endpoint | Access |
|---|---|---|
| POST | /auth/register | Public |
| POST | /auth/login | Public |

### AdminController

| Method | Endpoint | Access |
|---|---|---|
| GET | /admin/users | ADMIN |
| GET | /admin/users/{id} | ADMIN |
| POST | /admin/librarians | ADMIN |
| PATCH | /admin/users/{id}/status | ADMIN |

### BookController

| Method | Endpoint | Access |
|---|---|---|
| GET | /books | Public |
| GET | /books/{id} | Public |
| POST | /books | Staff |
| PUT | /books/{id} | Staff |
| DELETE | /books/{id} | Staff |

### AuthorController

| Method | Endpoint | Access |
|---|---|---|
| GET | /authors | Public |
| GET | /authors/{id} | Public |
| POST | /authors | Staff |
| PUT | /authors/{id} | Staff |
| DELETE | /authors/{id} | Staff |

### CategoryController

| Method | Endpoint | Access |
|---|---|---|
| GET | /categories | Public |
| GET | /categories/{id} | Public |
| POST | /categories | Staff |
| PUT | /categories/{id} | Staff |
| DELETE | /categories/{id} | Staff |

### BookRelationshipController

| Method | Endpoint | Access |
|---|---|---|
| GET | /books/{id}/relationships | Public |
| PUT | /books/{id}/relationships | Staff |

### BookCopyController

| Method | Endpoint | Access |
|---|---|---|
| POST | /inventory/copies | Staff |
| GET | /inventory/copies/{id} | Staff |
| GET | /inventory/books/{bookId}/copies | Staff |
| GET | /books/{bookId}/availability | Public |

### MemberController

| Method | Endpoint | Access |
|---|---|---|
| GET | /members | Staff |

### LoanController

| Method | Endpoint | Access |
|---|---|---|
| POST | /loans | Staff |
| PATCH | /loans/{id}/return | Staff |
| GET | /loans | Staff |
| GET | /loans/{id} | Staff |
| GET | /loans/me | MEMBER |

### DashboardController

| Method | Endpoint | Access |
|---|---|---|
| GET | /dashboard/staff | Staff |
| GET | /dashboard/member | MEMBER |

These access levels reflect the reviewed
SecurityConfig HTTP authorization rules.

## 4. Health Check

Request:

```http
GET /api/v1/health
```

Successful response:

```json
{
  "message": "LibTrack backend is running"
}
```

Status: 200 OK.

## 5. Login

Request:

```http
POST /api/v1/auth/login
Content-Type: application/json
```

Example body:

```json
{
  "email": "member@example.com",
  "password": "<your-password>"
}
```

Successful authentication returns a signed JWT
and authentication response information.

Actual credentials and JWTs must remain private.

## 6. Book Catalog Retrieval

The books collection supports two retrieval modes.

### 6.1 Retrieve All Books

```http
GET /api/v1/books
```

When none of the five recognized search or
pagination parameters are supplied, the controller
returns a List of Book objects.

### 6.2 Search and Pagination

```http
GET /api/v1/books?page=0&size=5&sortBy=title&direction=asc
```

| Parameter | Default | Description |
|---|---|---|
| page | 0 | Zero-based page index |
| size | 10 | Number of records per page |
| sortBy | id | Sorting field |
| direction | asc | Sorting direction |
| search | Empty string | Search text |

The paginated endpoint returns PageResponse<Book>.

### Search Example

```http
GET /api/v1/books?search=Clean&page=0&size=10&sortBy=title&direction=asc
```

### Descending Sort Example

```http
GET /api/v1/books?page=0&size=5&sortBy=title&direction=desc
```

### Second Page Example

```http
GET /api/v1/books?page=1&size=5&sortBy=title&direction=asc
```

The parameter name is direction, not sortDir.

## 7. Book Creation

Request:

```http
POST /api/v1/books
Authorization: Bearer <staff-token>
Content-Type: application/json
```

Illustrative request body:

```json
{
  "title": "Example Programming Book",
  "isbn": "<valid-unused-isbn>",
  "description": "An introductory programming resource."
}
```

The controller validates CreateBookRequest.

Successful response status:

    201 Created

## 8. Book Update and Deletion

Updating a valid book:

```http
PUT /api/v1/books/{id}
Authorization: Bearer <staff-token>
```

Request DTO: UpdateBookRequest.

Successful response:

    200 OK

Deleting an eligible book:

```http
DELETE /api/v1/books/{id}
Authorization: Bearer <staff-token>
```

Successful response:

    204 No Content

Application business rules and relational
constraints may prevent deletion.

## 9. Personal Borrowing History

```http
GET /api/v1/loans/me
Authorization: Bearer <member-token>
```

Illustrative response structure based on the
verified production response:

```json
[
  {
    "id": 2,
    "memberId": 4,
    "memberName": "Demo Member",
    "bookId": 2,
    "bookTitle": "Effective Java (3rd Edition)",
    "bookCopyId": 3,
    "copyCode": "LT-0003",
    "borrowedAt": "2026-12-11T06:44:42Z",
    "dueAt": "2026-12-25T06:44:42Z",
    "returnedAt": null,
    "status": "BORROWED",
    "overdue": false
  }
]
```

The authenticated member's identity determines
which personal borrowing records are retrieved.

## 10. Request DTOs

The backend contains thirteen request DTO classes.

| DTO | Responsibility |
|---|---|
| BookRelationshipsRequest | Book-author-category associations |
| BorrowBookRequest | Book issuing information |
| CreateAuthorRequest | Author creation |
| CreateBookCopyRequest | Physical inventory creation |
| CreateBookRequest | Book creation |
| CreateCategoryRequest | Category creation |
| CreateLibrarianRequest | Librarian account creation |
| LoginRequest | Authentication credentials |
| RegisterRequest | Member registration |
| UpdateAuthorRequest | Author modification |
| UpdateBookRequest | Book modification |
| UpdateCategoryRequest | Category modification |
| UpdateUserStatusRequest | Account status modification |

## 11. Response DTOs

The backend contains eleven response DTO classes.

| DTO | Responsibility |
|---|---|
| BookCopyResponse | Physical-copy information |
| BookRelationshipsResponse | Book associations |
| InventoryResponse | Inventory and availability information |
| LoanResponse | Borrowing records |
| LoginResponse | Login result |
| MemberDashboardResponse | Personal dashboard statistics |
| MemberLookupResponse | Staff member lookup information |
| PageResponse | Paginated results |
| RegisterResponse | Registration result |
| StaffDashboardResponse | Library-wide statistics |
| UserResponse | User administration information |

The DTO list describes intended responsibilities.

Exact DTO properties and validation annotations
remain defined in the Java source files.

Some catalog endpoints return entity objects
directly, as shown in BookController.

## 12. Security Configuration

The backend uses:

- BCrypt password encoding.
- Database-backed DaoAuthenticationProvider.
- AuthenticationManager.
- Stateless session management.
- OAuth2 Resource Server JWT authentication.
- JWT role claims mapped to ROLE_ authorities.
- Configurable CORS origins.
- Disabled HTTP Basic authentication.
- Disabled form login.

Unsupported operations on selected API groups
are explicitly denied.

Remaining unmatched requests require authentication.

## 13. CORS Configuration

Environment variable:

    APP_CORS_ALLOWED_ORIGINS

Default local origins:

    http://localhost:5173
    http://127.0.0.1:5173

Permitted methods:

- GET
- POST
- PUT
- PATCH
- DELETE
- OPTIONS

Permitted request headers:

- Authorization
- Content-Type
- Accept

Cookie-based cross-origin credentials are disabled.

Preflight maximum age: 3600 seconds.

CORS configuration applies to /api/**.

## 14. HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Resource created |
| 204 | Successful request without response body |
| 400 | Invalid request |
| 401 | Missing or invalid authentication |
| 403 | Insufficient permissions |
| 404 | Resource not found |
| 409 | Resource conflict |
| 500 | Unexpected server error |

Exact error handling depends on the operation
and application exception configuration.

## 15. Verified Production Requests

| Request | Authentication | Result |
|---|---|---|
| GET /health | None | 200 |
| GET /dashboard/staff | None | 401 |
| GET /dashboard/staff | Member JWT | 403 |
| GET /loans/me | Member JWT | 200 |
| GET /books with pagination | None | 200 |

The earlier pagination verification supplied
page, size and sortBy parameters and received
a successful paginated response.

The correct sorting-direction parameter was
subsequently confirmed from the controller source.

## 16. API Documentation Scope

This document provides a verified route reference,
HTTP authorization rules, book retrieval parameters
and selected request and response examples.

It is not a complete OpenAPI specification.

Exact DTO validation rules and every possible
error response remain defined in the source code.

## 17. Related Documentation

- [Project README](../README.md)
- [Software Requirements Specification](SRS.md)
- [System Architecture](ARCHITECTURE.md)
- [Database Design](DATABASE_DESIGN.md)
- [Testing Documentation](TESTING.md)
- [Deployment Documentation](DEPLOYMENT.md)

---

Prepared by Patlola Anudeep Reddy.

Document version: 1.0
