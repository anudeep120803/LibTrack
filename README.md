
# LibTrack - Library Management System

LibTrack is a full-stack library management system designed
to simplify book catalog management, library inventory,
user administration, and borrowing operations.

The project is currently under active development, with
the Spring Boot backend implemented in multiple modules
and a React frontend planned.

## Technology Stack

### Backend

- Java 21
- Spring Boot 4.2.0
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Jakarta Bean Validation
- Maven

### Database

- PostgreSQL 18

### Frontend (Planned)

- React
- JavaScript
- Vite
- Axios
- React Router
- Tailwind CSS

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
- JWT-based stateless authentication
- BCrypt password hashing
- Role-based access control
- ADMIN, LIBRARIAN and MEMBER roles
- Environment-based credential configuration

### Administrator Management

- User management
- Librarian account creation
- Account enabling and disabling
- Administrator account protection
- User searching, filtering, sorting and pagination

### Book Management

- Create, read, update and delete books
- ISBN validation and duplicate protection
- Book searching
- Sorting and pagination
- Request validation

### Authors and Categories

- Author CRUD operations
- Category CRUD operations
- Case-insensitive category duplicate checks
- Many-to-Many book-author relationships
- Many-to-Many book-category relationships
- Foreign key integrity protection

### Error Handling

- Centralized exception handling
- Custom HTTP error responses
- Input validation
- Authentication and authorization errors

## Role-Based Access Control

| Feature | ADMIN | LIBRARIAN | MEMBER |
|---------|-------|-----------|--------|
| Browse book catalog | Yes | Yes | Yes |
| Manage books | Yes | Yes | No |
| Manage authors | Yes | Yes | No |
| Manage categories | Yes | Yes | No |
| Manage users | Yes | No | No |
| Create librarian accounts | Yes | No | No |

Public users can browse the book, author and category catalogs.

## Application Architecture

The backend follows a layered architecture:

Client / React Frontend
        |
Spring Security and JWT
        |
REST Controllers
        |
Service Layer
        |
Repository Layer
        |
PostgreSQL Database

## Database Tables

- users
- roles
- user_roles
- books
- authors
- categories
- book_authors
- book_categories

## API Overview

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/health | Application health check |
| POST | /api/v1/auth/register | Register member |
| POST | /api/v1/auth/login | Authenticate user |
| GET | /api/v1/books | Retrieve book catalog |
| GET | /api/v1/books/{id} | Retrieve book |
| POST | /api/v1/books | Create book |
| PUT | /api/v1/books/{id} | Update book |
| DELETE | /api/v1/books/{id} | Delete book |
| GET | /api/v1/authors | Retrieve authors |
| GET | /api/v1/categories | Retrieve categories |
| GET | /api/v1/books/{id}/relationships | Retrieve associations |
| PUT | /api/v1/books/{id}/relationships | Update associations |
| GET | /api/v1/admin/users | Retrieve users |
| POST | /api/v1/admin/librarians | Create librarian |

## Local Setup

### Prerequisites

- Java 21
- PostgreSQL
- Git

### Database Setup

Create a PostgreSQL database named:

    libtrack_db

The default database username is postgres.
Update application.properties if your username differs.

### Environment Variables

Configure the following environment variables before
starting the application.

| Variable | Purpose |
|----------|---------|
| DB_PASSWORD | PostgreSQL password |
| JWT_SECRET | JWT signing secret |
| ADMIN_EMAIL | Initial administrator email |
| ADMIN_PASSWORD | Initial administrator password |

Use a strong JWT secret compatible with the application's
JWT configuration.

The administrator password must contain at least
12 characters and must not exceed 72 UTF-8 bytes.

Never commit actual credentials to the repository.

### Run the Backend

From the project root on Windows:

    cd backend
    .\mvnw.cmd spring-boot:run

The backend runs at:

    http://localhost:8080

Health endpoint:

    http://localhost:8080/api/v1/health

## Automated Testing

The project uses JUnit, Mockito and MockMvc for service,
controller and security testing.

Latest selected Book Management and RBAC regression results:

- Tests executed: 62
- Failures: 0
- Errors: 0
- Skipped: 0

Run the full test suite from the backend directory:

    .\mvnw.cmd test

A full test run may require local database and environment
configuration.

## Development Roadmap

- [x] Spring Boot and PostgreSQL setup
- [x] Authentication and JWT security
- [x] Role-based access control
- [x] Administrator management
- [x] Book CRUD and pagination
- [x] Authors and categories
- [x] Book relationship implementation
- [ ] Physical book inventory
- [ ] Borrowing and returning books
- [ ] Dashboard statistics
- [ ] React frontend
- [ ] Role-based dashboards
- [ ] CI/CD pipeline
- [ ] Application deployment

## Project Status

Actively under development.

This project demonstrates practical Java full-stack
development, REST API design, relational database modeling,
Spring Security, and automated software testing.
