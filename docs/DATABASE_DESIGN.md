
# Database Design

## LibTrack — Library Management System

| Document Information | Details |
|---|---|
| Project | LibTrack |
| Author | Patlola Anudeep Reddy |
| Version | 1.0 |
| Date | December 11, 2026 |
| Database | PostgreSQL |
| Production Hosting | Neon |
| Schema | public |

## 1. Database Overview

LibTrack uses PostgreSQL to maintain relational
library records, user accounts, catalog information,
physical inventory and borrowing transactions.

The production schema was inspected using PostgreSQL
metadata queries on December 11, 2026.

| Database Metric | Verified Count |
|---|---:|
| Tables | 10 |
| Columns | 37 |
| Primary keys | 10 |
| Foreign keys | 9 |
| Unique constraints | 5 |
| Check constraints | 2 |
| NOT NULL constraints | 32 |
| Total constraints | 58 |
| Indexes | 17 |
| Custom unique indexes | 2 |

## 2. Entity Relationship Diagram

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

    USERS {
        bigint id PK
        varchar email UK
        boolean enabled
        varchar full_name
        varchar password_hash
    }

    ROLES {
        bigint id PK
        varchar name UK
    }

    USER_ROLES {
        bigint user_id PK, FK
        bigint role_id PK, FK
    }

    BOOKS {
        bigint id PK
        varchar description
        varchar isbn UK
        varchar title
    }

    AUTHORS {
        bigint id PK
        varchar biography
        varchar name
    }

    CATEGORIES {
        bigint id PK
        varchar description
        varchar name UK
    }

    BOOK_AUTHORS {
        bigint book_id PK, FK
        bigint author_id PK, FK
    }

    BOOK_CATEGORIES {
        bigint book_id PK, FK
        bigint category_id PK, FK
    }

    BOOK_COPIES {
        bigint id PK
        varchar copy_code UK
        timestamptz created_at
        varchar status
        bigint version
        bigint book_id FK
    }

    LOANS {
        bigint id PK
        timestamptz borrowed_at
        timestamptz due_at
        timestamptz returned_at
        varchar status
        bigint version
        bigint book_copy_id FK
        bigint member_id FK
    }
```

## 3. Complete Data Dictionary

The following definitions are based on the actual
production database schema.

### 3.1 users

Stores application accounts.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| id | BIGINT | No | PK |
| email | VARCHAR(255) | No | UNIQUE |
| enabled | BOOLEAN | No | |
| full_name | VARCHAR(255) | No | |
| password_hash | VARCHAR(255) | No | |

Passwords are stored using BCrypt hashing.

The enabled field represents the account status.

### 3.2 roles

Stores application role definitions.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| id | BIGINT | No | PK |
| name | VARCHAR(255) | No | UNIQUE |

Application roles:

- ADMIN
- LIBRARIAN
- MEMBER

### 3.3 user_roles

Associates users with roles.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| user_id | BIGINT | No | PK, FK |
| role_id | BIGINT | No | PK, FK |

Composite primary key:

    (user_id, role_id)

Foreign keys:

- user_id references users(id).
- role_id references roles(id).

### 3.4 books

Stores catalog-level book information.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| id | BIGINT | No | PK |
| description | VARCHAR(255) | Yes | |
| isbn | VARCHAR(255) | No | UNIQUE |
| title | VARCHAR(255) | Yes | |

The title column currently permits NULL at the
database level. API request validation provides
a separate application-level validation layer.

Adding a database NOT NULL constraint for title
may be considered after validating existing records
and application requirements.

### 3.5 authors

Stores author information.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| id | BIGINT | No | PK |
| biography | VARCHAR(2000) | Yes | |
| name | VARCHAR(150) | No | |

### 3.6 categories

Stores catalog classifications.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| id | BIGINT | No | PK |
| description | VARCHAR(500) | Yes | |
| name | VARCHAR(100) | No | UNIQUE |

An additional expression-based unique index
enforces case-insensitive category uniqueness.

### 3.7 book_authors

Associates books with authors.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| book_id | BIGINT | No | PK, FK |
| author_id | BIGINT | No | PK, FK |

Composite primary key:

    (book_id, author_id)

Foreign keys:

- book_id references books(id).
- author_id references authors(id).

### 3.8 book_categories

Associates books with categories.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| book_id | BIGINT | No | PK, FK |
| category_id | BIGINT | No | PK, FK |

Composite primary key:

    (book_id, category_id)

Foreign keys:

- book_id references books(id).
- category_id references categories(id).

### 3.9 book_copies

Stores individual physical inventory records.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| id | BIGINT | No | PK |
| copy_code | VARCHAR(50) | No | UNIQUE |
| created_at | TIMESTAMP WITH TIME ZONE | No | |
| status | VARCHAR(20) | No | CHECK |
| version | BIGINT | No | |
| book_id | BIGINT | No | FK |

Foreign key:

- book_id references books(id).

Permitted status values:

- AVAILABLE
- BORROWED
- MAINTENANCE
- LOST

The version column supports version-based
concurrency control.

### 3.10 loans

Stores borrowing and returning transactions.

| Column | Data Type | Nullable | Key |
|---|---|---|---|
| id | BIGINT | No | PK |
| borrowed_at | TIMESTAMP WITH TIME ZONE | No | |
| due_at | TIMESTAMP WITH TIME ZONE | No | |
| returned_at | TIMESTAMP WITH TIME ZONE | Yes | |
| status | VARCHAR(20) | No | CHECK |
| version | BIGINT | No | |
| book_copy_id | BIGINT | No | FK |
| member_id | BIGINT | No | FK |

Foreign keys:

- book_copy_id references book_copies(id).
- member_id references users(id).

Permitted loan statuses:

- BORROWED
- RETURNED

Overdue information is derived from loan status
and due dates rather than stored as a separate
loan status.

## 4. Relationship Design

| Relationship | Cardinality |
|---|---|
| User and Role | Many-to-Many |
| Book and Author | Many-to-Many |
| Book and Category | Many-to-Many |
| Book and BookCopy | One-to-Many |
| User and Loan | One-to-Many |
| BookCopy and Loan | One-to-Many |

The three association tables use composite primary
keys to prevent duplicate relationships.

A book title may have several physical copies.

A physical copy may have multiple historical loans
but cannot have multiple active BORROWED loans.

## 5. Unique Constraints

The production schema contains the following five
ordinary unique constraints.

| Table | Unique Column |
|---|---|
| users | email |
| roles | name |
| books | isbn |
| categories | name |
| book_copies | copy_code |

Two additional uniqueness rules are implemented
using custom PostgreSQL indexes.

## 6. Check Constraints

### Physical Copy Status

The book_copies_status_check constraint restricts
inventory status values to AVAILABLE, BORROWED,
MAINTENANCE and LOST.

### Loan Status

The loans_status_check constraint restricts loan
status values to BORROWED and RETURNED.

These constraints protect the database from
unsupported status values.

## 7. Custom PostgreSQL Indexes

Both custom indexes were verified in the production
Neon database on December 11, 2026.

### 7.1 Case-Insensitive Category Uniqueness

```sql
CREATE UNIQUE INDEX IF NOT EXISTS categories_name_ci_unique
ON public.categories (LOWER(name));
```

This expression-based unique index prevents
category names that differ only by capitalization.

For example, Programming and programming cannot
exist as separate category names.

### 7.2 Active Loan Uniqueness

```sql
CREATE UNIQUE INDEX IF NOT EXISTS loans_one_active_copy
ON public.loans (book_copy_id)
WHERE status = 'BORROWED';
```

This partial unique index restricts each physical
copy to one active borrowed loan.

Returned loans remain outside the index predicate,
allowing historical borrowing records to be preserved.

Both indexes are maintained in:

    database/constraints.sql

## 8. Production Index Summary

The production schema contains 17 indexes.

| Index Purpose | Count |
|---|---:|
| Primary-key indexes | 10 |
| Ordinary uniqueness indexes | 5 |
| Custom unique indexes | 2 |
| Total | 17 |

All 17 indexes in the supplied schema export
are unique B-tree indexes.

## 9. Transaction Management

Borrowing and returning require coordinated
updates to loan and inventory records.

Transactional execution allows participating
database changes to be committed together.

A qualifying failure results in rollback rather
than incomplete database updates.

## 10. Optimistic Locking

The book_copies and loans tables contain
BIGINT version columns.

Version-based concurrency control can detect
conflicting updates to versioned records.

Optimistic locking works alongside application
validation, database constraints and transactions.

Broader concurrent-request stress testing remains
a potential future improvement.

## 11. Database Normalization

Independent application concepts are stored
in separate relational tables.

For example:

- Author information is not duplicated for every book.
- Book title information is not repeated for every copy.
- Loan history is maintained separately from inventory.
- User roles are maintained through an association table.

This design reduces unnecessary duplication and
supports consistent relational data management.

## 12. Database Access Technologies

- Spring Data JPA
- Hibernate ORM
- PostgreSQL JDBC
- Spring JdbcTemplate

JPA supports entity-based persistence.

JdbcTemplate supports explicit SQL queries and
dashboard aggregation.

## 13. Production Configuration

| Setting | Value |
|---|---|
| Provider | Neon |
| Region | Singapore |
| Database | neondb |
| Branch | production |
| Schema | public |

Production credentials are supplied through
backend environment variables.

Passwords and database connection credentials
must not be committed to the repository.

## 14. Verified Demonstration Dataset

Snapshot recorded on December 11, 2026.

| Record Type | Count |
|---|---:|
| Book titles | 10 |
| Authors | 5 |
| Categories | 8 |
| Physical copies | 20 |
| Total users | 7 |
| Registered members | 5 |
| Total loans | 5 |
| Active loans | 3 |
| Returned loans | 2 |
| Available copies | 17 |

These counts may change during normal application use.

## 15. Schema Verification

The production schema was inspected using:

- information_schema.columns
- pg_constraint
- pg_class
- pg_namespace
- pg_indexes

The schema exports were reviewed to verify
actual column definitions, nullability,
relationships, constraints and indexes.

No application user records or password hashes
were required for this inspection.

## 16. Future Improvements

- Additional database-level validation.
- Automated schema migration management.
- Concurrent transaction integration testing.
- Query execution plan analysis.
- Backup and recovery verification.
- Workload-based index optimization.

## 17. Related Documentation

- [Project README](../README.md)
- [Software Requirements Specification](SRS.md)
- [System Architecture](ARCHITECTURE.md)
- [REST API Documentation](API_DOCUMENTATION.md)
- [Testing Documentation](TESTING.md)
- [Deployment Documentation](DEPLOYMENT.md)

---

Prepared by Patlola Anudeep Reddy.

Document version: 1.0
