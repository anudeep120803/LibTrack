
# LibTrack - Library Management System

LibTrack is a full-stack library management application
designed to streamline library operations, including book
catalog management, physical inventory, user administration,
book borrowing, returns and dashboard reporting.

The core backend is implemented using Java, Spring Boot
and PostgreSQL. The React frontend is under development.

## Technology Stack

### Backend

- Java 21
- Spring Boot 4.2.0
- Spring Security
- Spring Data JPA
- Hibernate
- Spring JdbcTemplate
- JWT Authentication
- Jakarta Bean Validation
- Maven

### Database

- PostgreSQL 18

### Frontend (Planned)

- React
- JavaScript
- Vite
- Tailwind CSS
- Axios
- React Router
- Lucide React
- Recharts

### Testing and Development Tools

- JUnit 5
- Mockito
- MockMvc
- Postman
- pgAdmin
- Git and GitHub

## Implemented Features

### Authentication and Authorization

- Member registration and login
- Stateless JWT authentication
- BCrypt password hashing
- Role-based access control
- ADMIN, LIBRARIAN and MEMBER roles
- Environment-based credential configuration

### Administrator Management

- User administration
- Librarian account creation
- Enable and disable user accounts
- Administrator account protection
- User searching, filtering, sorting and pagination

### Book Catalog Management

- Book CRUD operations
- ISBN validation and duplicate protection
- Searching, sorting and pagination
- Author and category management
- Many-to-Many book-author relationships
- Many-to-Many book-category relationships
- Request validation

### Physical Book Inventory

- Individual physical book copies
- Unique copy identification codes
- Book availability statistics
- AVAILABLE, BORROWED, MAINTENANCE and LOST statuses
- Optimistic locking using JPA @Version
- Foreign key deletion protection

### Borrowing and Returning

- Staff-managed book issuing and returning
- Enabled-member validation
- Automatic 14-day borrowing period
- Duplicate borrowing prevention
- Automatic inventory status updates
- Transactional database operations
- Member-specific borrowing history
- Overdue loan detection
- Optimistic locking conflict handling
- PostgreSQL partial unique index for active loans

### Dashboard Reporting

- Staff dashboard statistics
- Member-specific dashboard statistics
- Book and inventory counts
- Active, returned and overdue loan counts
- Member account statistics
- Recent member borrowing history
- SQL aggregation using JdbcTemplate

### Error Handling and Security

- Centralized exception handling
- HTTP status-based error responses
- Input validation
- Database constraint handling
- CORS configuration for React development
- Role-based endpoint protection

## Role-Based Access Control

| Feature | ADMIN | LIBRARIAN | MEMBER |
|---------|-------|-----------|--------|
| Browse catalog | Yes | Yes | Yes |
| Check availability | Yes | Yes | Yes |
| Manage books | Yes | Yes | No |
| Manage authors and categories | Yes | Yes | No |
| Manage physical inventory | Yes | Yes | No |
| Issue and return books | Yes | Yes | No |
| View all loans | Yes | Yes | No |
| Staff dashboard | Yes | Yes | No |
| Manage users | Yes | No | No |
| Create librarians | Yes | No | No |
| Personal loan history | No | No | Yes |
| Member dashboard | No | No | Yes |

Public visitors can browse the catalog and check
book availability.

## Application Architecture

    React Frontend (under development)
                |
             REST API
                |
      Spring Security and JWT
                |
           Controllers
                |
          Service Layer
                |
      JPA / JDBC Repositories
                |
       PostgreSQL Database

## Database Design

The application uses the following tables:

- users
- roles
- user_roles
- books
- authors
- categories
- book_authors
- book_categories
- book_copies
- loans

### Key Relationships

- Users and roles: Many-to-Many
- Books and authors: Many-to-Many
- Books and categories: Many-to-Many
- Books and physical copies: One-to-Many
- Members and loans: One-to-Many
- Physical copies and historical loans: One-to-Many

## API Overview

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/health | Health check |
| POST | /api/v1/auth/register | Member registration |
| POST | /api/v1/auth/login | User login |
| GET | /api/v1/books | Browse books |
| GET | /api/v1/books/{id} | Retrieve book |
| POST | /api/v1/books | Create book |
| PUT | /api/v1/books/{id} | Update book |
| DELETE | /api/v1/books/{id} | Delete book |
| GET | /api/v1/authors | Browse authors |
| GET | /api/v1/categories | Browse categories |
| GET | /api/v1/admin/users | Manage users |
| POST | /api/v1/admin/librarians | Create librarian |
| PATCH | /api/v1/admin/users/{id}/status | Update account status |
| POST | /api/v1/inventory/copies | Create physical copy |
| GET | /api/v1/inventory/copies/{id} | Retrieve physical copy |
| GET | /api/v1/inventory/books/{bookId}/copies | Retrieve book copies |
| GET | /api/v1/books/{bookId}/availability | Check availability |
| POST | /api/v1/loans | Issue book |
| PATCH | /api/v1/loans/{id}/return | Return book |
| GET | /api/v1/loans | Retrieve all loans |
| GET | /api/v1/loans/{id} | Retrieve loan |
| GET | /api/v1/loans/me | Member loan history |
| GET | /api/v1/dashboard/staff | Staff statistics |
| GET | /api/v1/dashboard/member | Member statistics |

## Local Development Setup

### Prerequisites

- Java 21
- PostgreSQL
- Git
- Node.js and npm for frontend development

### Database Setup

Create a PostgreSQL database named:

    libtrack_db

The default database username is postgres.

Configure application.properties if your local
database username or connection URL differs.

### Environment Variables

Configure these environment variables before
starting the backend:

| Variable | Purpose |
|----------|---------|
| DB_PASSWORD | PostgreSQL password |
| JWT_SECRET | JWT signing secret |
| ADMIN_EMAIL | Initial administrator email |
| ADMIN_PASSWORD | Initial administrator password |

Use a strong JWT secret compatible with the
application's JWT configuration.

The administrator password must contain at least
12 characters and must not exceed 72 UTF-8 bytes.

Never commit actual credentials or access tokens.

### Run the Backend

From the project root on Windows:

    cd backend
    .\mvnw.cmd spring-boot:run

The backend runs at:

    http://localhost:8080

Health endpoint:

    http://localhost:8080/api/v1/health

### Database Constraints

After Hibernate creates the database tables,
execute the following SQL script against libtrack_db:

    database/constraints.sql

This script establishes important uniqueness
constraints for categories and active loans.

## Automated Testing

The project uses JUnit, Mockito and MockMvc
for automated service, controller and security testing.

Latest selected regression suite:

- Tests executed: 99
- Failures: 0
- Errors: 0
- Skipped: 0

Run the full test suite from the backend directory:

    .\mvnw.cmd test

Some tests may require local database and
environment configuration.

The selected regression results do not represent
full integration or production security coverage.

## Engineering Concepts Demonstrated

- REST API design
- Layered application architecture
- Dependency injection
- Object-relational mapping
- Role-based authorization
- JWT authentication
- Transaction management
- Optimistic locking
- Relational database constraints
- SQL aggregation and reporting
- DTO-based API design
- Unit and controller testing

## Development Roadmap

- [x] Spring Boot and PostgreSQL setup
- [x] Authentication and JWT security
- [x] Role-based access control
- [x] Administrator management
- [x] Book catalog management
- [x] Authors and categories
- [x] Book relationships
- [x] Physical book inventory
- [x] Borrowing and returning books
- [x] Dashboard statistics APIs
- [x] Local frontend CORS configuration
- [ ] React frontend
- [ ] Login and registration interfaces
- [ ] Role-based dashboards
- [ ] Catalog and inventory interfaces
- [ ] Loan management interfaces
- [ ] Full integration and concurrency testing
- [ ] Production security hardening
- [ ] GitHub Actions CI/CD
- [ ] Application deployment

## Project Status

Core backend implemented.

Frontend development is the next major milestone.

LibTrack demonstrates practical Java full-stack
development, secure REST API design, relational
database modeling and automated software testing.
