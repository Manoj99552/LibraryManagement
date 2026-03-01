# 📚 Library Management System — Complete Beginner Guide

A step-by-step guide to understanding and running the Library Management System built with Spring Boot.

---

## 📋 Table of Contents
1. [Project Overview](#-project-overview)
2. [Architecture Explained](#-architecture-explained)
3. [SQL Database Schema](#-sql-database-schema)
4. [How to Run in IntelliJ IDEA](#-how-to-run-in-intellij-idea)
5. [How to Run from Command Line](#-how-to-run-from-command-line)
6. [API Endpoints Reference](#-api-endpoints-reference)
7. [Postman Testing Guide](#-postman-testing-guide)
8. [Understanding Each Layer](#-understanding-each-layer)

---

## 🏗 Project Overview

This is a **Library Management System** REST API that lets you:
- 📖 **Browse & Search books** (Enquiry)
- 📗 **Checkout** (borrow) a book
- 📕 **Checkin** (return) a book
- 📒 **Reserve** a book for later
- 📚 **View library status** (available books)
- 👤 **Register** new members

### Users & Roles
| Role | Username | Password | Can Do |
|------|----------|----------|--------|
| LIBRARIAN | admin | admin123 | Add books, browse/search |
| MEMBER | john | john123 | Checkout, checkin, reserve, browse/search |

---

## 🧱 Architecture Explained

```
CLIENT (Postman/Browser)
    │
    ▼
┌──────────────────────┐
│    CONTROLLER Layer   │   ← Receives HTTP requests, returns HTTP responses
│  (BookController,     │
│   TransactionController│
│   AuthController)     │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│     SERVICE Layer     │   ← Contains business logic (rules, validation)
│  (BookService,        │
│   TransactionService, │
│   UserService)        │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│   REPOSITORY Layer    │   ← Talks to the database
│  (BookRepository,     │
│   UserRepository,     │
│   BookTransactionRepo)│
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│      DATABASE         │   ← MySQL / H2 stores the actual data
│  (users, books,       │
│   book_transactions)  │
└──────────────────────┘
```

### Folder Structure
```
LibraryManagement/
├── pom.xml                          ← Maven dependencies
├── src/main/java/com/library/management/
│   ├── LibraryManagementApplication.java  ← Main entry point
│   ├── config/                      ← Security & startup config
│   │   ├── SecurityConfig.java      ← WHO can access WHAT
│   │   └── DataInitializer.java     ← Seeds sample data
│   ├── model/                       ← Database entity classes
│   │   ├── Book.java
│   │   ├── User.java
│   │   ├── BookTransaction.java
│   │   ├── Role.java
│   │   ├── TransactionType.java
│   │   └── TransactionStatus.java
│   ├── repository/                  ← Database query interfaces
│   │   ├── BookRepository.java
│   │   ├── UserRepository.java
│   │   └── BookTransactionRepository.java
│   ├── service/                     ← Business logic
│   │   ├── BookService.java
│   │   ├── TransactionService.java
│   │   ├── UserService.java
│   │   └── CustomUserDetailsService.java
│   ├── controller/                  ← REST API endpoints
│   │   ├── BookController.java
│   │   ├── TransactionController.java
│   │   └── AuthController.java
│   └── dto/                         ← Data Transfer Objects
│       ├── BookRequest.java
│       ├── RegisterRequest.java
│       ├── TransactionRequest.java
│       └── ApiResponse.java
└── src/main/resources/
    ├── application.properties       ← MySQL config
    └── application-h2.properties    ← H2 config (for testing without MySQL)
```

---

## 🗄 SQL Database Schema

Hibernate creates these tables automatically. Here's what they look like:

### Table: `users`
```sql
CREATE TABLE users (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(255) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,        -- BCrypt hashed!
    full_name VARCHAR(255) NOT NULL,
    email     VARCHAR(255),
    role      VARCHAR(50)  NOT NULL         -- ROLE_LIBRARIAN or ROLE_MEMBER
);
```

### Table: `books`
```sql
CREATE TABLE books (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(255) NOT NULL,
    author           VARCHAR(255) NOT NULL,
    isbn             VARCHAR(255) UNIQUE,
    category         VARCHAR(255),
    total_copies     INT NOT NULL,
    available_copies INT NOT NULL
);
```

### Table: `book_transactions`
```sql
CREATE TABLE book_transactions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT NOT NULL,           -- FK → users.id
    book_id          BIGINT NOT NULL,           -- FK → books.id
    type             VARCHAR(50) NOT NULL,       -- CHECKOUT or RESERVATION
    status           VARCHAR(50) NOT NULL,       -- ACTIVE, COMPLETED, CANCELLED
    transaction_date DATETIME NOT NULL,
    due_date         DATETIME,
    return_date      DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (book_id) REFERENCES books(id)
);
```

---

## 🖥 How to Run in IntelliJ IDEA

### Step 1: Open the Project
1. Open IntelliJ IDEA
2. Click **File → Open**
3. Navigate to `C:\Users\mks94\Documents\Projects\Spark2.0-jdbc\LibraryManagement`
4. Click **OK**
5. IntelliJ will detect it as a Maven project and download dependencies

### Step 2: Set Up MySQL Database
1. Open MySQL Workbench or MySQL command line
2. Run: `CREATE DATABASE library_db;`
3. Update `application.properties` with your MySQL username/password if different from `root/root`

### Step 3: Run the Application
1. Open `src/main/java/com/library/management/LibraryManagementApplication.java`
2. Click the **green play button** ▶ next to the `main` method
3. Wait for the console to show:
```
========================================
  Library Management System is RUNNING
  URL: http://localhost:8080
========================================
```

### Alternative: Run without MySQL (H2 In-Memory Database)
1. Go to **Run → Edit Configurations**
2. Under **VM Options**, add: `-Dspring.profiles.active=h2`
3. Run the application (no MySQL needed!)
4. Access H2 Console at: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:library_db`
   - Username: `sa`, Password: (leave empty)

---

## 💻 How to Run from Command Line

### With MySQL:
```bash
cd c:\Users\mks94\Documents\Projects\Spark2.0-jdbc\LibraryManagement
.\mvnw.cmd spring-boot:run
```

### With H2 (no MySQL needed):
```bash
cd c:\Users\mks94\Documents\Projects\Spark2.0-jdbc\LibraryManagement
.\mvnw.cmd spring-boot:run -D"spring-boot.run.profiles=h2"
```

---

## 📡 API Endpoints Reference

### 🔓 Public Endpoints (No Auth Required)
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/auth/register` | Register a new member |

### 📖 Book Endpoints (Any Authenticated User)
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/books` | List all books |
| GET | `/api/books/available` | List available books |
| GET | `/api/books/search?keyword=java` | Search books |

### 📖 Book Management (LIBRARIAN Only)
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/books` | Add a new book |

### 📋 Transaction Endpoints (MEMBER Only)
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/transactions/checkout` | Borrow a book |
| POST | `/api/transactions/checkin` | Return a book |
| POST | `/api/transactions/reserve` | Reserve a book |
| GET | `/api/transactions/my` | View my history |

---

## 🧪 Postman Testing Guide

### Setup Basic Auth in Postman
1. Click on the **Authorization** tab
2. Select **Type: Basic Auth**
3. Enter username and password

---

### Test 1: Register a New User
```
POST http://localhost:8080/api/auth/register
Authorization: None
Content-Type: application/json

Body:
{
    "username": "alice",
    "password": "alice123",
    "fullName": "Alice Smith",
    "email": "alice@example.com"
}

Expected Response (201 Created):
{
    "success": true,
    "message": "User registered successfully! You can now login with Basic Auth.",
    "data": {
        "id": 3,
        "username": "alice",
        "fullName": "Alice Smith",
        "email": "alice@example.com",
        "role": "ROLE_MEMBER"
    }
}
```

---

### Test 2: List All Books
```
GET http://localhost:8080/api/books
Authorization: Basic Auth (john / john123)

Expected Response (200 OK):
{
    "success": true,
    "message": "Found 5 books",
    "data": [
        {
            "id": 1,
            "title": "Java Programming",
            "author": "James Gosling",
            "isbn": "978-0134685991",
            "category": "Programming",
            "totalCopies": 5,
            "availableCopies": 5
        },
        ...
    ]
}
```

---

### Test 3: Search Books (Enquiry)
```
GET http://localhost:8080/api/books/search?keyword=java
Authorization: Basic Auth (john / john123)

Expected Response (200 OK):
{
    "success": true,
    "message": "Found 1 books matching 'java'",
    "data": [
        {
            "id": 1,
            "title": "Java Programming",
            "author": "James Gosling",
            ...
        }
    ]
}
```

---

### Test 4: Add a New Book (Librarian Only)
```
POST http://localhost:8080/api/books
Authorization: Basic Auth (admin / admin123)
Content-Type: application/json

Body:
{
    "title": "Effective Java",
    "author": "Joshua Bloch",
    "isbn": "978-0134685997",
    "category": "Programming",
    "totalCopies": 3
}

Expected Response (201 Created):
{
    "success": true,
    "message": "Book added successfully!",
    "data": {
        "id": 6,
        "title": "Effective Java",
        ...
        "totalCopies": 3,
        "availableCopies": 3
    }
}
```

---

### Test 5: Checkout (Borrow) a Book
```
POST http://localhost:8080/api/transactions/checkout
Authorization: Basic Auth (john / john123)
Content-Type: application/json

Body:
{
    "bookId": 1
}

Expected Response (201 Created):
{
    "success": true,
    "message": "Book 'Java Programming' checked out successfully! Due date: 2026-03-15T12:30:00",
    "data": {
        "id": 1,
        "type": "CHECKOUT",
        "status": "ACTIVE",
        "transactionDate": "2026-03-01T12:30:00",
        "dueDate": "2026-03-15T12:30:00",
        "returnDate": null
    }
}
```

---

### Test 6: Checkin (Return) a Book
```
POST http://localhost:8080/api/transactions/checkin
Authorization: Basic Auth (john / john123)
Content-Type: application/json

Body:
{
    "bookId": 1
}

Expected Response (200 OK):
{
    "success": true,
    "message": "Book 'Java Programming' returned successfully!",
    "data": {
        "id": 1,
        "type": "CHECKOUT",
        "status": "COMPLETED",
        "returnDate": "2026-03-01T13:00:00"
    }
}
```

---

### Test 7: Reserve a Book
```
POST http://localhost:8080/api/transactions/reserve
Authorization: Basic Auth (john / john123)
Content-Type: application/json

Body:
{
    "bookId": 2
}

Expected Response (201 Created):
{
    "success": true,
    "message": "Book 'Spring Boot in Action' reserved successfully!",
    "data": {
        "id": 2,
        "type": "RESERVATION",
        "status": "ACTIVE"
    }
}
```

---

### Test 8: View My Transactions
```
GET http://localhost:8080/api/transactions/my
Authorization: Basic Auth (john / john123)

Expected Response (200 OK):
{
    "success": true,
    "message": "Found 2 transactions",
    "data": [ ... list of all your checkouts and reservations ... ]
}
```

---

### Test 9: View Available Books (Library Services)
```
GET http://localhost:8080/api/books/available
Authorization: Basic Auth (john / john123)

Expected Response (200 OK):
{
    "success": true,
    "message": "Found 5 available books",
    "data": [ ... only books with availableCopies > 0 ... ]
}
```

---

## 🧠 Understanding Each Layer

### 1. Model Layer (The "What")
**Files:** `Book.java`, `User.java`, `BookTransaction.java`, `Role.java`, etc.

Think of these as **blueprints**. They define WHAT data looks like.
- A `Book` has: title, author, isbn, category, copies
- A `User` has: username, password, name, email, role
- A `BookTransaction` links: which user + which book + what action + when

**JPA annotations** like `@Entity`, `@Id`, `@Column` tell Hibernate how to create database tables from these classes.

### 2. Repository Layer (The "Where")
**Files:** `BookRepository.java`, `UserRepository.java`, `BookTransactionRepository.java`

Think of these as **database assistants**. They know WHERE to find data.
- Spring Data JPA gives us `save()`, `findById()`, `findAll()`, `delete()` for FREE
- We just define interfaces — Spring writes the SQL!
- Custom methods like `findByUsername()` are auto-generated from the method name

### 3. Service Layer (The "How")
**Files:** `BookService.java`, `TransactionService.java`, `UserService.java`

Think of these as **managers**. They know HOW things should work.
- "To checkout: check availability → check for duplicates → decrease copies → save transaction"
- "To register: check username is unique → encrypt password → save user"
- Business rules and validations live here

### 4. Controller Layer (The "Who")
**Files:** `BookController.java`, `TransactionController.java`, `AuthController.java`

Think of these as **receptionists**. They handle WHO is asking and WHAT they want.
- Receive HTTP requests from clients
- Call the appropriate service method
- Return JSON responses

### 5. Config Layer (The "Rules")
**Files:** `SecurityConfig.java`, `DataInitializer.java`

Think of these as the **administration office** that sets up rules and initial data.

### 6. DTO Layer (The "Envelope")
**Files:** `BookRequest.java`, `RegisterRequest.java`, `TransactionRequest.java`, `ApiResponse.java`

Think of these as **envelopes** for data. They control what data goes in and out.

---

## ❓ Common Errors & Solutions

| Error | Cause | Solution |
|-------|-------|----------|
| `Access denied for user 'root'@'localhost'` | Wrong MySQL password | Update password in `application.properties` |
| `Communications link failure` | MySQL not running | Start MySQL service |
| `Database 'library_db' doesn't exist` | Database not created | Run `CREATE DATABASE library_db;` in MySQL |
| `401 Unauthorized` | Wrong/missing credentials | Check Basic Auth in Postman |
| `403 Forbidden` | Wrong role for this endpoint | Use correct user role |

---

**🎉 Happy Learning! Feel free to experiment and modify the code!**
