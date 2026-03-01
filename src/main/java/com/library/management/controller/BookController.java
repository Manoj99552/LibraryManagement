package com.library.management.controller;

import com.library.management.dto.ApiResponse;
import com.library.management.dto.BookRequest;
import com.library.management.model.Book;
import com.library.management.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * =====================================================================
 * BookController - REST API endpoints for book operations
 * =====================================================================
 *
 * WHAT IS A CONTROLLER?
 * A Controller is the ENTRY POINT for HTTP requests.
 * When a client (Postman, browser, or frontend app) sends a request,
 * the Controller receives it, calls the appropriate Service method,
 * and returns the response.
 *
 * Client (Postman) → Controller → Service → Repository → Database
 *
 * @RestController:
 *                  Combines @Controller + @ResponseBody.
 *                  Every method's return value is automatically converted to
 *                  JSON.
 *
 *                  @RequestMapping("/api/books"):
 *                  All endpoints in this controller start with /api/books
 *                  Example: http://localhost:8080/api/books
 *
 *                  THIS CONTROLLER HANDLES:
 *                  POST /api/books → Add a new book (LIBRARIAN only)
 *                  GET /api/books → List all books
 *                  GET /api/books/available → List available books only
 *                  GET /api/books/search → Search books by keyword
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    /**
     * ADD A NEW BOOK (LIBRARIAN only)
     * ================================
     * HTTP Method: POST
     * URL: http://localhost:8080/api/books
     * Auth: Basic Auth (admin / admin123)
     *
     * REQUEST BODY (JSON):
     * {
     * "title": "Java Programming",
     * "author": "James Gosling",
     * "isbn": "978-0134685991",
     * "category": "Programming",
     * "totalCopies": 5
     * }
     *
     * RESPONSE:
     * {
     * "success": true,
     * "message": "Book added successfully!",
     * "data": { ... book details ... }
     * }
     *
     * @RequestBody tells Spring: "Convert the JSON in the request body to a
     *              BookRequest object"
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Book>> addBook(@RequestBody BookRequest request) {
        try {
            Book book = bookService.addBook(request);
            return ResponseEntity
                    .status(HttpStatus.CREATED) // 201 Created
                    .body(ApiResponse.success("Book added successfully!", book));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest() // 400 Bad Request
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * GET ALL BOOKS (Any authenticated user)
     * ========================================
     * HTTP Method: GET
     * URL: http://localhost:8080/api/books
     * Auth: Basic Auth (any valid user)
     *
     * RESPONSE: List of all books in the library
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Book>>> getAllBooks() {
        List<Book> books = bookService.getAllBooks();
        return ResponseEntity.ok(
                ApiResponse.success("Found " + books.size() + " books", books));
    }

    /**
     * GET AVAILABLE BOOKS ONLY (Library Services feature)
     * ====================================================
     * HTTP Method: GET
     * URL: http://localhost:8080/api/books/available
     * Auth: Basic Auth (any valid user)
     *
     * Returns only books that have available copies > 0.
     */
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Book>>> getAvailableBooks() {
        List<Book> books = bookService.getAvailableBooks();
        return ResponseEntity.ok(
                ApiResponse.success("Found " + books.size() + " available books", books));
    }

    /**
     * SEARCH BOOKS BY KEYWORD (Enquiry feature)
     * ============================================
     * HTTP Method: GET
     * URL: http://localhost:8080/api/books/search?keyword=java
     * Auth: Basic Auth (any valid user)
     *
     * @RequestParam("keyword") extracts the "keyword" from the query string.
     * Example: /search?keyword=java → keyword = "java"
     *
     * Searches across title, author, AND category.
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Book>>> searchBooks(
            @RequestParam("keyword") String keyword) {
        List<Book> books = bookService.searchBooks(keyword);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Found " + books.size() + " books matching '" + keyword + "'",
                        books));
    }
}
