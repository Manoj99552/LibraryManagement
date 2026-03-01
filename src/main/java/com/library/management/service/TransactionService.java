package com.library.management.service;

import com.library.management.model.*;
import com.library.management.repository.BookTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * =====================================================================
 * TransactionService - Business logic for checkout, checkin, reservation
 * =====================================================================
 *
 * This is the MOST IMPORTANT service in our library system.
 * It handles the core library operations:
 *
 * 1. CHECKOUT (Borrow a book)
 * - Member takes a book home
 * - Available copies decrease by 1
 * - A CHECKOUT transaction is created
 *
 * 2. CHECKIN (Return a book)
 * - Member returns a book
 * - Available copies increase by 1
 * - The CHECKOUT transaction is marked COMPLETED
 *
 * 3. RESERVE (Book a book for later)
 * - Member reserves a book (even if currently unavailable)
 * - A RESERVATION transaction is created
 *
 * @Transactional:
 *                 This annotation ensures that database operations in a method
 *                 happen
 *                 as a SINGLE UNIT. If anything fails, ALL changes are ROLLED
 *                 BACK.
 *
 *                 Example: During checkout, if saving the transaction fails
 *                 AFTER
 *                 decreasing available copies, the available copies change is
 *                 also undone.
 *                 This prevents data inconsistency.
 */
@Service
public class TransactionService {

    @Autowired
    private BookTransactionRepository transactionRepository;

    @Autowired
    private BookService bookService;

    /**
     * CHECKOUT a book (member borrows a book).
     *
     * BUSINESS RULES:
     * 1. The book must exist
     * 2. There must be available copies (can't borrow what's not on the shelf)
     * 3. The member must NOT already have this book checked out (no duplicates)
     *
     * WHAT HAPPENS:
     * 1. Find the book by ID
     * 2. Check if available copies > 0
     * 3. Check if user already has this book checked out
     * 4. Decrease available copies by 1
     * 5. Create a new CHECKOUT transaction with due date (14 days)
     *
     * @param user   the member who wants to borrow the book
     * @param bookId the ID of the book to borrow
     * @return the created BookTransaction
     */
    @Transactional // All-or-nothing: if anything fails, rollback everything
    public BookTransaction checkoutBook(User user, Long bookId) {
        // Step 1: Find the book
        Book book = bookService.getBookById(bookId);

        // Step 2: Check availability
        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException(
                    "Sorry! '" + book.getTitle() + "' has no available copies. " +
                            "You can RESERVE it instead.");
        }

        // Step 3: Check if user already has this book checked out
        transactionRepository.findByUserAndBookAndTypeAndStatus(
                user, book, TransactionType.CHECKOUT, TransactionStatus.ACTIVE).ifPresent(t -> {
                    throw new RuntimeException(
                            "You already have '" + book.getTitle() + "' checked out! " +
                                    "Please return it first.");
                });

        // Step 4: Decrease available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);

        // Step 5: Create and save the transaction
        BookTransaction transaction = new BookTransaction(user, book, TransactionType.CHECKOUT);
        return transactionRepository.save(transaction);
    }

    /**
     * CHECKIN a book (member returns a book).
     *
     * WHAT HAPPENS:
     * 1. Find the book by ID
     * 2. Find the member's ACTIVE CHECKOUT for this book
     * 3. Increase available copies by 1
     * 4. Mark the transaction as COMPLETED
     * 5. Set the return date
     *
     * @param user   the member returning the book
     * @param bookId the ID of the book being returned
     * @return the updated BookTransaction
     */
    @Transactional
    public BookTransaction checkinBook(User user, Long bookId) {
        // Step 1: Find the book
        Book book = bookService.getBookById(bookId);

        // Step 2: Find the active checkout transaction
        BookTransaction transaction = transactionRepository
                .findByUserAndBookAndTypeAndStatus(
                        user, book, TransactionType.CHECKOUT, TransactionStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException(
                        "You don't have '" + book.getTitle() + "' checked out!"));

        // Step 3: Increase available copies (book is back on the shelf)
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        // Step 4: Mark transaction as COMPLETED
        transaction.setStatus(TransactionStatus.COMPLETED);

        // Step 5: Record when the book was returned
        transaction.setReturnDate(LocalDateTime.now());

        // Save and return the updated transaction
        return transactionRepository.save(transaction);
    }

    /**
     * RESERVE a book (member reserves for later pickup).
     *
     * Unlike checkout, reservation does NOT affect available copies.
     * It simply creates a record that the member wants this book.
     *
     * BUSINESS RULES:
     * 1. The book must exist
     * 2. The member must NOT already have an active reservation for this book
     *
     * @param user   the member making the reservation
     * @param bookId the ID of the book to reserve
     * @return the created BookTransaction
     */
    @Transactional
    public BookTransaction reserveBook(User user, Long bookId) {
        // Step 1: Find the book
        Book book = bookService.getBookById(bookId);

        // Step 2: Check if user already has an active reservation
        transactionRepository.findByUserAndBookAndTypeAndStatus(
                user, book, TransactionType.RESERVATION, TransactionStatus.ACTIVE).ifPresent(t -> {
                    throw new RuntimeException(
                            "You already have an active reservation for '" + book.getTitle() + "'!");
                });

        // Step 3: Create and save the reservation
        BookTransaction transaction = new BookTransaction(user, book, TransactionType.RESERVATION);
        return transactionRepository.save(transaction);
    }

    /**
     * GET all transactions for a specific user.
     * Shows the member their complete borrowing and reservation history.
     *
     * @param user the member whose history to retrieve
     * @return list of all transactions
     */
    public List<BookTransaction> getUserTransactions(User user) {
        return transactionRepository.findByUser(user);
    }
}
