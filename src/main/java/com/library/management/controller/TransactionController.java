package com.library.management.controller;

import com.library.management.dto.ApiResponse;
import com.library.management.dto.TransactionRequest;
import com.library.management.model.BookTransaction;
import com.library.management.model.User;
import com.library.management.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * =====================================================================
 * TransactionController - REST API for checkout, checkin, reservation
 * =====================================================================
 *
 * THIS CONTROLLER HANDLES THE CORE LIBRARY OPERATIONS:
 * POST /api/transactions/checkout → Borrow a book
 * POST /api/transactions/checkin → Return a book
 * POST /api/transactions/reserve → Reserve a book
 * GET /api/transactions/my → View my transaction history
 *
 * IMPORTANT: Only MEMBER role can access these endpoints (enforced in
 * SecurityConfig).
 *
 * @AuthenticationPrincipal:
 *                           This magical annotation injects the CURRENTLY
 *                           LOGGED-IN USER.
 *                           When a member sends a request with Basic Auth,
 *                           Spring Security
 *                           authenticates them and makes the User object
 *                           available.
 *
 *                           Without this, we'd have to:
 *                           1. Read the Authorization header
 *                           2. Decode the Base64
 *                           3. Look up the user manually
 *
 *                           With this annotation, Spring does ALL of that for
 *                           us!
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * CHECKOUT A BOOK (Borrow)
     * =========================
     * HTTP Method: POST
     * URL: http://localhost:8080/api/transactions/checkout
     * Auth: Basic Auth (john / john123 - must be a MEMBER)
     *
     * REQUEST BODY:
     * {
     * "bookId": 1
     * }
     *
     * WHAT HAPPENS:
     * 1. Spring Security authenticates the user (john)
     * 2. @AuthenticationPrincipal injects the User object
     * 3. TransactionService.checkoutBook() is called
     * 4. Book's available copies decrease by 1
     * 5. A new CHECKOUT transaction is created
     *
     * @param user    the logged-in member (injected by Spring Security)
     * @param request contains the bookId to checkout
     */
    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<BookTransaction>> checkoutBook(
            @AuthenticationPrincipal User user,
            @RequestBody TransactionRequest request) {
        try {
            BookTransaction transaction = transactionService.checkoutBook(user, request.getBookId());
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                            "Book '" + transaction.getBook().getTitle() + "' checked out successfully! " +
                                    "Due date: " + transaction.getDueDate(),
                            transaction));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * CHECKIN A BOOK (Return)
     * ========================
     * HTTP Method: POST
     * URL: http://localhost:8080/api/transactions/checkin
     * Auth: Basic Auth (john / john123 - must be a MEMBER)
     *
     * REQUEST BODY:
     * {
     * "bookId": 1
     * }
     *
     * WHAT HAPPENS:
     * 1. Finds the user's ACTIVE CHECKOUT for this book
     * 2. Book's available copies increase by 1
     * 3. Transaction status changes to COMPLETED
     * 4. Return date is recorded
     */
    @PostMapping("/checkin")
    public ResponseEntity<ApiResponse<BookTransaction>> checkinBook(
            @AuthenticationPrincipal User user,
            @RequestBody TransactionRequest request) {
        try {
            BookTransaction transaction = transactionService.checkinBook(user, request.getBookId());
            return ResponseEntity.ok(
                    ApiResponse.success(
                            "Book '" + transaction.getBook().getTitle() + "' returned successfully!",
                            transaction));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * RESERVE A BOOK
     * ===============
     * HTTP Method: POST
     * URL: http://localhost:8080/api/transactions/reserve
     * Auth: Basic Auth (john / john123 - must be a MEMBER)
     *
     * REQUEST BODY:
     * {
     * "bookId": 1
     * }
     *
     * Unlike checkout, reservation does NOT decrease available copies.
     * It simply records that the member wants this book.
     */
    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<BookTransaction>> reserveBook(
            @AuthenticationPrincipal User user,
            @RequestBody TransactionRequest request) {
        try {
            BookTransaction transaction = transactionService.reserveBook(user, request.getBookId());
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                            "Book '" + transaction.getBook().getTitle() + "' reserved successfully!",
                            transaction));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * VIEW MY TRANSACTIONS (History)
     * ===============================
     * HTTP Method: GET
     * URL: http://localhost:8080/api/transactions/my
     * Auth: Basic Auth (john / john123 - must be a MEMBER)
     *
     * Returns all checkout and reservation history for the logged-in member.
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<BookTransaction>>> getMyTransactions(
            @AuthenticationPrincipal User user) {
        List<BookTransaction> transactions = transactionService.getUserTransactions(user);
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Found " + transactions.size() + " transactions",
                        transactions));
    }
}
