# 📚 Library Management System

A beginner-friendly **REST API** for managing a library, built with **Spring Boot 3.2.3** and **Java 17**.

Members can search, borrow, return, and reserve books. Librarians can add new books to the catalog. The API uses **Spring Security with HTTP Basic Auth** for authentication and role-based access control.

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 📖 **Enquiry** | Search books by title, author, or category |
| 📚 **Library Services** | View all books and their availability |
| 📗 **Book Checkout** | Borrow a book (available copies decrease) |
| 📕 **Book Checkin** | Return a borrowed book (available copies increase) |
| 📒 **Book Reservation** | Reserve a book for later pickup |
| 👤 **User Registration** | Register new library members |
| 🔐 **Authentication** | HTTP Basic Auth with role-based access (LIBRARIAN / MEMBER) |

---

## 📋 Prerequisites

Before running this application, make sure you have:

| Requirement | Version | Download |
|-------------|---------|----------|
| **Java JDK** | 17 or higher | [Download](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html) |
| **MySQL** | 8.0+ *(optional — H2 is available)* | [Download](https://dev.mysql.com/downloads/installer/) |
| **Postman** | Latest | [Download](https://www.postman.com/downloads/) |
| **Git** | Latest | [Download](https://git-scm.com/downloads) |

> **Note:** Maven is NOT required — the project includes a Maven Wrapper (`mvnw.cmd`) that downloads Maven automatically.

---

## 🛠 Installation & Setup

### Step 1: Clone or Navigate to the Project

```bash
cd c:\Users\mks94\Documents\Projects\Spark2.0-jdbc\LibraryManagement
```

### Step 2: Set Up the Database

**Option A — MySQL (Recommended for production-like setup):**

Open MySQL Workbench or MySQL command line and run:

```sql
CREATE DATABASE library_db;
```

Then open `src/main/resources/application.properties` and update credentials if needed:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_db
spring.datasource.username=root
spring.datasource.password=root    # ← Change to YOUR MySQL password
```

**Option B — H2 In-Memory (No MySQL needed — great for quick testing):**

No setup required! Just use the H2 profile when running (see below).

### Step 3: Verify Java Version

```bash
java -version
```

You should see `java version "17.x.x"` or higher.

---

## 🚀 CLI Commands to Build & Run

### Compile the Project

```bash
.\mvnw.cmd compile
```

Expected output:
```
[INFO] Compiling 23 source files with javac [debug release 17]
[INFO] BUILD SUCCESS
```

### Run with MySQL

```bash
.\mvnw.cmd spring-boot:run
```

### Run with H2 (No MySQL Required)

```bash
.\mvnw.cmd spring-boot:run -D"spring-boot.run.profiles=h2"
```

### Run Tests

```bash
.\mvnw.cmd test
```

### Package as JAR

```bash
.\mvnw.cmd package -DskipTests
java -jar target\management-0.0.1-SNAPSHOT.jar
```

### Successful Startup Output

When the app starts, you'll see:

```
========================================
  Library Management System is RUNNING
  URL: http://localhost:8080
========================================

====================================================
  📚 Sample Data Ready! Use these accounts to test:
  🔑 Librarian -> username: admin, password: admin123
  🔑 Member    -> username: john,  password: john123
====================================================
```

---

## 🔑 Pre-Created Test Accounts

The app automatically seeds these users on first run:

| Role | Username | Password | Permissions |
|------|----------|----------|-------------|
| **LIBRARIAN** | `admin` | `admin123` | Add books, browse, search |
| **MEMBER** | `john` | `john123` | Checkout, checkin, reserve, browse, search |

---

## 📡 API Documentation

Base URL: `http://localhost:8080`

### Authentication

All endpoints (except registration) require **HTTP Basic Auth**.

In Postman:
1. Go to the **Authorization** tab
2. Select Type: **Basic Auth**
3. Enter the username and password

---

### 1. 👤 Register a New User

Creates a new MEMBER account. **No authentication required.**

```
POST /api/auth/register
```

**Request Body:**

```json
{
    "username": "alice",
    "password": "alice123",
    "fullName": "Alice Smith",
    "email": "alice@example.com"
}
```

**Success Response (201 Created):**

```json
{
    "success": true,
    "message": "User registered successfully! You can now login with Basic Auth.",
    "data": {
        "id": 3,
        "username": "alice",
        "fullName": "Alice Smith",
        "email": "alice@example.com",
        "role": "ROLE_MEMBER",
        "enabled": true,
        "authorities": [{ "authority": "ROLE_MEMBER" }],
        "accountNonExpired": true,
        "accountNonLocked": true,
        "credentialsNonExpired": true
    }
}
```

**Error Response (400 Bad Request) — Username already taken:**

```json
{
    "success": false,
    "message": "Username 'alice' is already taken!",
    "data": null
}
```

---

### 2. 📖 Get All Books

Lists every book in the library. **Requires authentication (any role).**

```
GET /api/books
Authorization: Basic Auth (john / john123)
```

**Success Response (200 OK):**

```json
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
        {
            "id": 2,
            "title": "Spring Boot in Action",
            "author": "Craig Walls",
            "isbn": "978-1617292545",
            "category": "Framework",
            "totalCopies": 3,
            "availableCopies": 3
        }
    ]
}
```

---

### 3. 📗 Get Available Books

Lists only books with `availableCopies > 0`. **Requires authentication.**

```
GET /api/books/available
Authorization: Basic Auth (john / john123)
```

**Success Response (200 OK):**

```json
{
    "success": true,
    "message": "Found 5 available books",
    "data": [
        {
            "id": 1,
            "title": "Java Programming",
            "author": "James Gosling",
            "totalCopies": 5,
            "availableCopies": 5
        }
    ]
}
```

---

### 4. 🔍 Search Books (Enquiry)

Searches across title, author, AND category. **Requires authentication.**

```
GET /api/books/search?keyword=java
Authorization: Basic Auth (john / john123)
```

**Success Response (200 OK):**

```json
{
    "success": true,
    "message": "Found 1 books matching 'java'",
    "data": [
        {
            "id": 1,
            "title": "Java Programming",
            "author": "James Gosling",
            "isbn": "978-0134685991",
            "category": "Programming",
            "totalCopies": 5,
            "availableCopies": 5
        }
    ]
}
```

---

### 5. ➕ Add a New Book (Librarian Only)

Adds a book to the library catalog. **Only LIBRARIAN role can access.**

```
POST /api/books
Authorization: Basic Auth (admin / admin123)
Content-Type: application/json
```

**Request Body:**

```json
{
    "title": "Effective Java",
    "author": "Joshua Bloch",
    "isbn": "978-0134685997",
    "category": "Programming",
    "totalCopies": 3
}
```

**Success Response (201 Created):**

```json
{
    "success": true,
    "message": "Book added successfully!",
    "data": {
        "id": 6,
        "title": "Effective Java",
        "author": "Joshua Bloch",
        "isbn": "978-0134685997",
        "category": "Programming",
        "totalCopies": 3,
        "availableCopies": 3
    }
}
```

**Error Response (403 Forbidden) — If a MEMBER tries this:**

Spring Security returns `403 Forbidden` automatically.

---

### 6. 📗 Checkout a Book (Borrow)

Borrows a book. Available copies decrease by 1. Due date is set to 14 days from now. **Only MEMBER role.**

```
POST /api/transactions/checkout
Authorization: Basic Auth (john / john123)
Content-Type: application/json
```

**Request Body:**

```json
{
    "bookId": 1
}
```

**Success Response (201 Created):**

```json
{
    "success": true,
    "message": "Book 'Java Programming' checked out successfully! Due date: 2026-03-15T22:56:00",
    "data": {
        "id": 1,
        "type": "CHECKOUT",
        "status": "ACTIVE",
        "transactionDate": "2026-03-01T22:56:00",
        "dueDate": "2026-03-15T22:56:00",
        "returnDate": null,
        "book": {
            "id": 1,
            "title": "Java Programming",
            "availableCopies": 4
        },
        "user": {
            "id": 2,
            "username": "john"
        }
    }
}
```

**Error Response (400 Bad Request) — No copies available:**

```json
{
    "success": false,
    "message": "Sorry! 'Java Programming' has no available copies. You can RESERVE it instead.",
    "data": null
}
```

**Error Response (400 Bad Request) — Already checked out:**

```json
{
    "success": false,
    "message": "You already have 'Java Programming' checked out! Please return it first.",
    "data": null
}
```

---

### 7. 📕 Checkin a Book (Return)

Returns a previously borrowed book. Available copies increase by 1. Transaction is marked COMPLETED. **Only MEMBER role.**

```
POST /api/transactions/checkin
Authorization: Basic Auth (john / john123)
Content-Type: application/json
```

**Request Body:**

```json
{
    "bookId": 1
}
```

**Success Response (200 OK):**

```json
{
    "success": true,
    "message": "Book 'Java Programming' returned successfully!",
    "data": {
        "id": 1,
        "type": "CHECKOUT",
        "status": "COMPLETED",
        "transactionDate": "2026-03-01T22:56:00",
        "dueDate": "2026-03-15T22:56:00",
        "returnDate": "2026-03-01T23:10:00"
    }
}
```

**Error Response (400 Bad Request) — Book not checked out:**

```json
{
    "success": false,
    "message": "You don't have 'Java Programming' checked out!",
    "data": null
}
```

---

### 8. 📒 Reserve a Book

Reserves a book for later pickup. Does NOT decrease available copies. **Only MEMBER role.**

```
POST /api/transactions/reserve
Authorization: Basic Auth (john / john123)
Content-Type: application/json
```

**Request Body:**

```json
{
    "bookId": 2
}
```

**Success Response (201 Created):**

```json
{
    "success": true,
    "message": "Book 'Spring Boot in Action' reserved successfully!",
    "data": {
        "id": 2,
        "type": "RESERVATION",
        "status": "ACTIVE",
        "transactionDate": "2026-03-01T22:56:00",
        "dueDate": null,
        "returnDate": null
    }
}
```

---

### 9. 📋 View My Transactions

Retrieves all checkouts and reservations for the logged-in member. **Only MEMBER role.**

```
GET /api/transactions/my
Authorization: Basic Auth (john / john123)
```

**Success Response (200 OK):**

```json
{
    "success": true,
    "message": "Found 2 transactions",
    "data": [
        {
            "id": 1,
            "type": "CHECKOUT",
            "status": "COMPLETED",
            "transactionDate": "2026-03-01T22:56:00",
            "dueDate": "2026-03-15T22:56:00",
            "returnDate": "2026-03-01T23:10:00"
        },
        {
            "id": 2,
            "type": "RESERVATION",
            "status": "ACTIVE",
            "transactionDate": "2026-03-01T22:56:00"
        }
    ]
}
```

---

## 🧪 Steps to Test the APIs

Follow these steps in order in **Postman**:

### Step 1: Start the Application

```bash
.\mvnw.cmd spring-boot:run -D"spring-boot.run.profiles=h2"
```

Wait until you see `Library Management System is RUNNING`.

### Step 2: Test Registration (No Auth)

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `http://localhost:8080/api/auth/register` |
| Auth | None |
| Body | `{"username":"alice","password":"alice123","fullName":"Alice Smith","email":"alice@example.com"}` |

✅ Expected: 201 Created

### Step 3: Browse All Books

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `http://localhost:8080/api/books` |
| Auth | Basic Auth → `john` / `john123` |

✅ Expected: 200 OK with 5 books

### Step 4: Search for Books

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `http://localhost:8080/api/books/search?keyword=spring` |
| Auth | Basic Auth → `john` / `john123` |

✅ Expected: 200 OK with matching books

### Step 5: Checkout a Book

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `http://localhost:8080/api/transactions/checkout` |
| Auth | Basic Auth → `john` / `john123` |
| Body | `{"bookId": 1}` |

✅ Expected: 201 Created, availableCopies decreased by 1

### Step 6: Check Available Books (Should show 1 less copy)

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `http://localhost:8080/api/books/available` |
| Auth | Basic Auth → `john` / `john123` |

✅ Expected: Book ID 1 now has `availableCopies: 4` instead of 5

### Step 7: Return the Book

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `http://localhost:8080/api/transactions/checkin` |
| Auth | Basic Auth → `john` / `john123` |
| Body | `{"bookId": 1}` |

✅ Expected: 200 OK, status changed to COMPLETED, availableCopies back to 5

### Step 8: Reserve a Book

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `http://localhost:8080/api/transactions/reserve` |
| Auth | Basic Auth → `john` / `john123` |
| Body | `{"bookId": 3}` |

✅ Expected: 201 Created, reservation is ACTIVE

### Step 9: View My Transaction History

| Field | Value |
|-------|-------|
| Method | `GET` |
| URL | `http://localhost:8080/api/transactions/my` |
| Auth | Basic Auth → `john` / `john123` |

✅ Expected: 200 OK with list of all your transactions

### Step 10: Add a New Book (as Librarian)

| Field | Value |
|-------|-------|
| Method | `POST` |
| URL | `http://localhost:8080/api/books` |
| Auth | Basic Auth → `admin` / `admin123` |
| Body | `{"title":"Effective Java","author":"Joshua Bloch","isbn":"978-0134685997","category":"Programming","totalCopies":3}` |

✅ Expected: 201 Created

---

## 🏗 Project Architecture

```
Client (Postman)
    │
    ▼
Controller  ──→  receives HTTP request, returns JSON response
    │
    ▼
 Service    ──→  business logic (rules, validation)
    │
    ▼
Repository  ──→  talks to the database (auto-generated SQL)
    │
    ▼
 Database   ──→  MySQL or H2 stores the data
```

---

## 📁 Project Structure

```
LibraryManagement/
├── pom.xml
├── README.md
├── src/main/java/com/library/management/
│   ├── LibraryManagementApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   └── DataInitializer.java
│   ├── model/
│   │   ├── Book.java
│   │   ├── User.java
│   │   ├── BookTransaction.java
│   │   ├── Role.java
│   │   ├── TransactionType.java
│   │   └── TransactionStatus.java
│   ├── repository/
│   │   ├── BookRepository.java
│   │   ├── UserRepository.java
│   │   └── BookTransactionRepository.java
│   ├── service/
│   │   ├── BookService.java
│   │   ├── TransactionService.java
│   │   ├── UserService.java
│   │   └── CustomUserDetailsService.java
│   ├── controller/
│   │   ├── BookController.java
│   │   ├── TransactionController.java
│   │   └── AuthController.java
│   └── dto/
│       ├── BookRequest.java
│       ├── RegisterRequest.java
│       ├── TransactionRequest.java
│       └── ApiResponse.java
└── src/main/resources/
    ├── application.properties
    └── application-h2.properties
```

---

## ❓ Troubleshooting

| Error | Cause | Fix |
|-------|-------|-----|
| `Access denied for user 'root'@'localhost'` | Wrong MySQL password | Update `spring.datasource.password` in `application.properties` |
| `Communications link failure` | MySQL is not running | Start MySQL service |
| `Unknown database 'library_db'` | Database not created | Run `CREATE DATABASE library_db;` |
| `401 Unauthorized` | Wrong or missing credentials | Set Basic Auth in Postman |
| `403 Forbidden` | Your role doesn't have permission | Use the correct user (admin for adding books, john for transactions) |

---

## 🧰 Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Programming language |
| Spring Boot 3.2.3 | Application framework |
| Spring Security | Authentication & Authorization |
| Spring Data JPA | Database access |
| Hibernate | ORM (Object-Relational Mapping) |
| MySQL | Production database |
| H2 | In-memory testing database |
| Maven | Build tool |

---

## 📄 License

This project is created for **learning purposes**. Feel free to use and modify it.
