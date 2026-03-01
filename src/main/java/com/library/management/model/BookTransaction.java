package com.library.management.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * =====================================================================
 * BookTransaction ENTITY - Records every checkout, return, and reservation
 * =====================================================================
 *
 * This is the HEART of the library system. Every time a member:
 * - Checks out a book -> A new transaction is created (type=CHECKOUT,
 * status=ACTIVE)
 * - Returns a book -> The transaction status changes to COMPLETED
 * - Reserves a book -> A new transaction is created (type=RESERVATION,
 * status=ACTIVE)
 *
 * RELATIONSHIPS:
 * BookTransaction ----> User (Many transactions belong to one user)
 * BookTransaction ----> Book (Many transactions can reference one book)
 *
 * @ManyToOne means: "Many transactions can belong to ONE user" and
 *            "Many transactions can reference ONE book"
 *
 *            REAL-LIFE ANALOGY:
 *            Think of this as a RECEIPT or LOG ENTRY:
 *            "On March 1, John (member) checked out 'Java Programming'. Due by
 *            March 15."
 *
 *            DATABASE TABLE CREATED:
 *            +----+---------+---------+-----------+--------+------------------+------------------+------------------+
 *            | id | user_id | book_id | type | status | transaction_date |
 *            due_date | return_date |
 *            +----+---------+---------+-----------+--------+------------------+------------------+------------------+
 *            | 1 | 2 | 1 | CHECKOUT | ACTIVE | 2026-03-01 10:00 | 2026-03-15
 *            10:00 | null |
 *            | 2 | 2 | 3 | RESERVATION| ACTIVE| 2026-03-01 11:00 | null | null
 *            |
 *            +----+---------+---------+-----------+--------+------------------+------------------+------------------+
 */
@Entity
@Table(name = "book_transactions")
public class BookTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The USER who performed this transaction.
     *
     * @ManyToOne: Many transactions can belong to one user.
     *             Think: "John has borrowed 5 books" = 5 transactions, 1 user.
     *
     * @JoinColumn(name = "user_id"): In the database, this creates a column
     *                  called "user_id" that stores the ID of the related user.
     */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * The BOOK involved in this transaction.
     *
     * @ManyToOne: Many transactions can reference one book.
     *             Think: "'Java Programming' has been borrowed 10 times" = 10
     *             transactions, 1 book.
     */
    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    /**
     * Type of transaction: CHECKOUT or RESERVATION.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    /**
     * Current status: ACTIVE, COMPLETED, or CANCELLED.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    /**
     * When the transaction was created.
     * Automatically set to the current date/time.
     */
    @Column(nullable = false)
    private LocalDateTime transactionDate;

    /**
     * When the book should be returned (only for CHECKOUT).
     * Typically 14 days from the checkout date.
     */
    private LocalDateTime dueDate;

    /**
     * When the book was actually returned (only set when book is returned).
     * null means the book hasn't been returned yet.
     */
    private LocalDateTime returnDate;

    // =====================================================================
    // CONSTRUCTORS
    // =====================================================================

    public BookTransaction() {
    }

    public BookTransaction(User user, Book book, TransactionType type) {
        this.user = user;
        this.book = book;
        this.type = type;
        this.status = TransactionStatus.ACTIVE; // New transactions are always ACTIVE
        this.transactionDate = LocalDateTime.now(); // Set to current time
        if (type == TransactionType.CHECKOUT) {
            this.dueDate = LocalDateTime.now().plusDays(14); // Due in 14 days
        }
    }

    // =====================================================================
    // GETTERS AND SETTERS
    // =====================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }
}
